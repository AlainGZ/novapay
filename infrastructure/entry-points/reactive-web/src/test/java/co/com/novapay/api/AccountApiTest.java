package co.com.novapay.api;

import co.com.novapay.api.account.AccountHandler;
import co.com.novapay.api.dto.AmountRequest;
import co.com.novapay.api.dto.TransferRequest;
import co.com.novapay.api.error.ApiExceptionFilter;
import co.com.novapay.api.transaction.TransferHandler;
import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.shared.EntityNotFoundException;
import co.com.novapay.model.shared.InsufficientFundsException;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.transaction.Transaction;
import co.com.novapay.usecase.account.CreateAccountUseCase;
import co.com.novapay.usecase.account.DepositUseCase;
import co.com.novapay.usecase.account.GetAccountUseCase;
import co.com.novapay.usecase.account.WithdrawUseCase;
import co.com.novapay.usecase.transaction.TransferUseCase;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.reactive.ReactiveSecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.reactive.ReactiveUserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;


@WebFluxTest(excludeAutoConfiguration = {
		ReactiveSecurityAutoConfiguration.class,
		ReactiveUserDetailsServiceAutoConfiguration.class
})
@Import({ApiRouter.class, AccountHandler.class, TransferHandler.class, ApiExceptionFilter.class})
class AccountApiTest {

	@Autowired WebTestClient client;

	@MockitoBean CreateAccountUseCase createAccount;
	@MockitoBean GetAccountUseCase getAccount;
	@MockitoBean DepositUseCase deposit;
	@MockitoBean WithdrawUseCase withdraw;
	@MockitoBean TransferUseCase transfer;
	@MockitoBean co.com.novapay.api.auth.AuthHandler authHandler;
	@MockitoBean GetTransactionHistoryUseCase getHistory;

	@Test
	void depositarEnCuentaInexistenteDevuelve404() {
		Mockito.when(deposit.deposit(any(), any()))
				.thenReturn(Mono.error(new EntityNotFoundException("cuenta no encontrada")));

		client.post().uri("/accounts/{id}/deposits", AccountId.newId().value())
				.bodyValue(new AmountRequest(new BigDecimal("50"), "USD"))
				.exchange()
				.expectStatus().isNotFound();
	}

	@Test
	void retiroSinFondosDevuelve422() {
		Mockito.when(withdraw.withdraw(any(), any()))
				.thenReturn(Mono.error(new InsufficientFundsException("saldo insuficiente")));

		client.post().uri("/accounts/{id}/withdrawals", AccountId.newId().value())
				.bodyValue(new AmountRequest(new BigDecimal("999"), "USD"))
				.exchange()
				.expectStatus().isEqualTo(422);
	}

	@Test
	void transferenciaDevuelve201() {
		Transaction tx = Transaction
				.transfer(AccountId.newId(), AccountId.newId(), Money.of("70", "USD"))
				.complete();
		Mockito.when(transfer.transfer(any(), any(), any())).thenReturn(Mono.just(tx));

		client.post().uri("/transfers")
				.bodyValue(new TransferRequest(
						AccountId.newId().value().toString(),
						AccountId.newId().value().toString(),
						new BigDecimal("70"), "USD"))
				.exchange()
				.expectStatus().isCreated()
				.expectBody().jsonPath("$.status").isEqualTo("COMPLETED");
	}
}
