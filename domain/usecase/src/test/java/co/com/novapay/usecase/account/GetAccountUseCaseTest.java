package co.com.novapay.usecase.account;

import co.com.novapay.model.account.Account;
import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.account.gateways.AccountRepository;
import co.com.novapay.model.shared.EntityNotFoundException;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.user.UserId;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class GetAccountUseCaseTest {

	@Test
	void devuelveLaCuentaCuandoExiste(){
		AccountId id = AccountId.newId();
		Account cuenta = Account.rehydrate(id, "ACC-1", UserId.newId(), Money.of("100", "USD"), 0L);
		AccountRepository repo = mock(AccountRepository.class);
		when(repo.findById(id)).thenReturn(Mono.just(cuenta));

		StepVerifier.create(new GetAccountUseCase(repo).getById(id))
				.expectNext(cuenta)
				.verifyComplete();
	}

	@Test
	void lanzaNotFoundCuandoNoExiste(){
		AccountId id = AccountId.newId();
		AccountRepository repo = mock(AccountRepository.class);
		when(repo.findById(id)).thenReturn(Mono.empty());

		StepVerifier.create(new GetAccountUseCase(repo).getById(id))
				.expectError(EntityNotFoundException.class)
				.verify();
	}
}
