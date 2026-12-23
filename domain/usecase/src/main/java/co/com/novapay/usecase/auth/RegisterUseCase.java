package co.com.novapay.usecase.auth;

import co.com.novapay.model.shared.DomainMessages;
import co.com.novapay.model.shared.EmailAlreadyUsedException;
import co.com.novapay.model.user.Email;
import co.com.novapay.model.user.User;
import co.com.novapay.model.user.gateways.PasswordHasher;
import co.com.novapay.model.user.gateways.UserRepository;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

public class RegisterUseCase {

	private final UserRepository userRepository;
	private final PasswordHasher passwordHasher;

	public RegisterUseCase(UserRepository userRepository, PasswordHasher passwordHasher) {
		this.userRepository = userRepository;
		this.passwordHasher = passwordHasher;
	}

	public Mono<User> register(Email email, String rawPassword) {
		return userRepository.existsByEmail(email)
				.flatMap(exists -> Boolean.TRUE.equals(exists)
						? Mono.error(new EmailAlreadyUsedException(DomainMessages.EMAIL_ALREADY_USED.formatted(email.value())))
						: hashAndSave(email, rawPassword));
	}

	private Mono<User> hashAndSave(Email email, String rawPassword) {

		return Mono.fromCallable(() -> passwordHasher.hash(rawPassword))
				.subscribeOn(Schedulers.boundedElastic())
				.map(hash -> User.register(email, hash))
				.flatMap(userRepository::save);
	}

}
