package co.com.novapay.usecase.auth;

import co.com.novapay.model.shared.EmailAlreadyUsedException;
import co.com.novapay.model.user.Email;
import co.com.novapay.model.user.Role;
import co.com.novapay.model.user.User;
import co.com.novapay.model.user.gateways.PasswordHasher;
import co.com.novapay.model.user.gateways.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;

class RegisterUseCaseTest {

	@Test
	void registraUsuarioNuevoConRolClienteYContrasenaHasheada() {
		UserRepository repo = Mockito.mock(UserRepository.class);
		PasswordHasher hasher = Mockito.mock(PasswordHasher.class);
		Mockito.when(repo.existsByEmail(any())).thenReturn(Mono.just(false));
		Mockito.when(hasher.hash("secret123")).thenReturn("HASH");
		Mockito.when(repo.save(any(User.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

		StepVerifier.create(new RegisterUseCase(repo, hasher).register(Email.of("a@b.com"), "secret123"))
				.assertNext(user -> {
					assertThat(user.role()).isEqualTo(Role.CLIENTE);
					assertThat(user.passwordHash()).isEqualTo("HASH");
				})
				.verifyComplete();
	}

	@Test
	void fallaSiElCorreoYaEstaRegistrado() {
		UserRepository repo = Mockito.mock(UserRepository.class);
		PasswordHasher hasher = Mockito.mock(PasswordHasher.class);
		Mockito.when(repo.existsByEmail(any())).thenReturn(Mono.just(true));

		StepVerifier.create(new RegisterUseCase(repo, hasher).register(Email.of("a@b.com"), "secret123"))
				.expectError(EmailAlreadyUsedException.class)
				.verify();
	}
}