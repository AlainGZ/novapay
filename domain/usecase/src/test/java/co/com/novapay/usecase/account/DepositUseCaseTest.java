package co.com.novapay.usecase.account;

import co.com.novapay.model.account.Account;
import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.account.gateways.AccountRepository;
import co.com.novapay.model.shared.EntityNotFoundException;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.user.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DepositUseCaseTest {

	private AccountRepository accountRepository;
	private DepositUseCase useCase;

	@BeforeEach
	void setUp(){
		accountRepository = mock(AccountRepository.class);
		useCase = new DepositUseCase(accountRepository);
	}

	@Test
	void depositarSobreUnaCuentaExistente(){
		AccountId id = AccountId.newId();
		Account cuenta = Account.rehydrate(id, "ACC-1", UserId.newId(), Money.of("100", "USD"), 3L);

		when(accountRepository.findById(id)).thenReturn(Mono.just(cuenta));
		when(accountRepository.save(any(Account.class)))
				.thenAnswer(inv -> Mono.just(inv.getArgument(0)));

		StepVerifier.create(useCase.deposit(id, Money.of("50", "USD")))
				.assertNext(result -> {
					org.assertj.core.api.Assertions.assertThat(result.version()).isEqualTo(4);
				}).verifyComplete();
	}

	@Test
	void fallaSiLaCuentaNoExiste(){
		AccountId id = AccountId.newId();
		when(accountRepository.findById(id)).thenReturn(Mono.empty());

		StepVerifier.create(useCase.deposit(id, Money.of("50", "USD")))
				.expectError(EntityNotFoundException.class)
				.verify();
	}

}
