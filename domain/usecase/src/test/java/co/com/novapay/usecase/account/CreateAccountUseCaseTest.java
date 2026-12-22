package co.com.novapay.usecase.account;

import co.com.novapay.model.account.Account;
import co.com.novapay.model.account.gateways.AccountRepository;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.user.UserId;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


public class CreateAccountUseCaseTest {

	private static final Currency USD = Currency.getInstance("USD");

	@Test
	void abreCuentaConSaldoCeroYNumeroGenerado() {
		AccountRepository repo = mock(AccountRepository.class);
		when(repo.save(any(Account.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));
		CreateAccountUseCase useCase = new CreateAccountUseCase(repo);

		StepVerifier.create(useCase.create(UserId.newId(), USD))
				.assertNext(a -> {
					assertThat(a.balance()).isEqualTo(Money.zero(USD));
					assertThat(a.accountNumber()).startsWith("ACC-");
					assertThat(a.version()).isZero();
				})
				.verifyComplete();
	}
}
