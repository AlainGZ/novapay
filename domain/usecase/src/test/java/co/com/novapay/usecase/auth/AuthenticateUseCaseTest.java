package co.com.novapay.usecase.auth;

import co.com.novapay.model.shared.InvalidCredentialsException;
import co.com.novapay.model.user.Email;
import co.com.novapay.model.user.Role;
import co.com.novapay.model.user.User;
import co.com.novapay.model.user.UserId;
import co.com.novapay.model.user.gateways.PasswordHasher;
import co.com.novapay.model.user.gateways.TokenProvider;
import co.com.novapay.model.user.gateways.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;

class AuthenticateUseCaseTest {

	private static User unUsuario() {
		return User.rehydrate(UserId.newId(), Email.of("a@b.com"), "HASH", Role.CLIENTE);
	}

	@Test
	void devuelveTokenConCredencialesValidas() {
		UserRepository repo = Mockito.mock(UserRepository.class);
		PasswordHasher hasher = Mockito.mock(PasswordHasher.class);
		TokenProvider tokens = Mockito.mock(TokenProvider.class);
		Mockito.when(repo.findByEmail(any())).thenReturn(Mono.just(unUsuario()));
		Mockito.when(hasher.matches("secret123", "HASH")).thenReturn(true);
		Mockito.when(tokens.generate(any())).thenReturn("jwt-token");

		StepVerifier.create(new AuthenticateUseCase(repo, hasher, tokens).authenticate(Email.of("a@b.com"), "secret123"))
				.expectNext("jwt-token")
				.verifyComplete();
	}

	@Test
	void fallaConContrasenaIncorrecta() {
		UserRepository repo = Mockito.mock(UserRepository.class);
		PasswordHasher hasher = Mockito.mock(PasswordHasher.class);
		TokenProvider tokens = Mockito.mock(TokenProvider.class);
		Mockito.when(repo.findByEmail(any())).thenReturn(Mono.just(unUsuario()));
		Mockito.when(hasher.matches(any(), any())).thenReturn(false);

		StepVerifier.create(new AuthenticateUseCase(repo, hasher, tokens).authenticate(Email.of("a@b.com"), "mala"))
				.expectError(InvalidCredentialsException.class)
				.verify();
	}

	@Test
	void fallaSiElCorreoNoExiste() {
		UserRepository repo = Mockito.mock(UserRepository.class);
		PasswordHasher hasher = Mockito.mock(PasswordHasher.class);
		TokenProvider tokens = Mockito.mock(TokenProvider.class);
		Mockito.when(repo.findByEmail(any())).thenReturn(Mono.empty());

		StepVerifier.create(new AuthenticateUseCase(repo, hasher, tokens).authenticate(Email.of("x@y.com"), "secret123"))
				.expectError(InvalidCredentialsException.class)
				.verify();
	}
}