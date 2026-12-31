package co.com.novapay.usecase.transaction;

import co.com.novapay.model.account.Account;
import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.account.gateways.AccountRepository;
import co.com.novapay.model.shared.InsufficientFundsException;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.shared.TransactionManager;
import co.com.novapay.model.transaction.Transaction;
import co.com.novapay.model.transaction.TransactionStatus;
import co.com.novapay.model.transaction.gateways.AuditLogGateway;
import co.com.novapay.model.transaction.gateways.TransactionRepository;
import co.com.novapay.model.user.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TransferUseCaseTest {

	private AccountRepository accountRepository;
	private TransactionRepository transactionRepository;
	private TransferUseCase useCase;
	private AuditLogGateway auditLog;

	private final TransactionManager passthroughTxManager = new TransactionManager() {
		@Override
		public <T> Mono<T> executeInTransaction(Mono<T> action) {
			return action;
		}
	};

	@BeforeEach
	void setUp() {
		accountRepository = mock(AccountRepository.class);
		transactionRepository = mock(TransactionRepository.class);
		auditLog = mock(AuditLogGateway.class);
		Mockito.when(auditLog.record(any())).thenReturn(Mono.<Void>empty());
		useCase = new TransferUseCase(accountRepository, transactionRepository, passthroughTxManager, auditLog);
	}

	private Account cuenta(AccountId id, String saldo) {
		return Account.rehydrate(id, "ACC-" + id.value(), UserId.newId(), Money.of(saldo, "USD"), 0L);
	}

	@Test
	void transfiereEntreDosCuentas() {
		AccountId origen = AccountId.newId();
		AccountId destino = AccountId.newId();
		when(accountRepository.findById(origen)).thenReturn(Mono.just(cuenta(origen, "100")));
		when(accountRepository.findById(destino)).thenReturn(Mono.just(cuenta(destino, "0")));
		when(accountRepository.save(any(Account.class)))
				.thenAnswer(inv -> Mono.just(inv.getArgument(0)));
		when(transactionRepository.save(any(Transaction.class)))
				.thenAnswer(inv -> Mono.just(inv.getArgument(0)));

		StepVerifier.create(useCase.transfer(origen, destino, Money.of("70", "USD")))
				.assertNext(tx -> assertThat(tx.status()).isEqualTo(TransactionStatus.COMPLETED))
				.verifyComplete();
	}

	@Test
	void fallaSiElOrigenNoTieneFondos() {
		AccountId origen = AccountId.newId();
		AccountId destino = AccountId.newId();
		when(accountRepository.findById(origen)).thenReturn(Mono.just(cuenta(origen, "10")));
		when(accountRepository.findById(destino)).thenReturn(Mono.just(cuenta(destino, "0")));

		StepVerifier.create(useCase.transfer(origen, destino, Money.of("70", "USD")))
				.expectError(InsufficientFundsException.class)
				.verify();
	}
}