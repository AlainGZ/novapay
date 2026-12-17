package co.com.novapay.usecase.account;

import co.com.novapay.model.account.Account;
import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.account.gateways.AccountRepository;
import co.com.novapay.model.shared.InsufficientFundsException;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.user.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class WithdrawUseCaseTest {

	private AccountRepository accountRepository;
	private WithdrawUseCase useCase;

	@BeforeEach
	void setUp(){
		accountRepository = mock(AccountRepository.class);
		useCase = new WithdrawUseCase(accountRepository);
	}

	@Test
	void retirarConFondosSuficientes(){
		AccountId id = AccountId.newId();
		Account cuenta = Account.rehydrate(id, "ACC-1", UserId.newId(), Money.of("100", "USD"), 0L);
		when(accountRepository.findById(id)).thenReturn(Mono.just(cuenta));
		when(accountRepository.save(any(Account.class)))
				.thenAnswer(inv -> Mono.just(inv.getArgument(0)));

		StepVerifier.create(useCase.withdraw(id, Money.of("40", "USD")))
				.assertNext(result -> assertThat(result.balance()).isEqualTo(Money.of("60.00", "USD")))
				.verifyComplete();
	}

	@Test
	void fallaPorFondosInsuficientes(){
		AccountId id = AccountId.newId();
		Account cuenta = Account.rehydrate(id, "ACC-1", UserId.newId(), Money.of("30", "USD"), 0L);
		when(accountRepository.findById(id)).thenReturn(Mono.just(cuenta));

		StepVerifier.create(useCase.withdraw(id, Money.of("50","USD")))
				.expectError(InsufficientFundsException.class)
				.verify();
	}
}
