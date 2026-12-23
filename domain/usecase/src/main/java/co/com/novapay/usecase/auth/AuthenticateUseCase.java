package co.com.novapay.usecase.auth;

import co.com.novapay.model.shared.DomainMessages;
import co.com.novapay.model.shared.InvalidCredentialsException;
import co.com.novapay.model.user.Email;
import co.com.novapay.model.user.gateways.PasswordHasher;
import co.com.novapay.model.user.gateways.TokenProvider;
import co.com.novapay.model.user.gateways.UserRepository;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

public class AuthenticateUseCase {

	private final UserRepository userRepository;
	private final PasswordHasher passwordHasher;
	private final TokenProvider tokenProvider;

	public AuthenticateUseCase(UserRepository userRepository, PasswordHasher passwordHasher, TokenProvider tokenProvider){
		this.userRepository = userRepository;
		this.passwordHasher = passwordHasher;
		this.tokenProvider = tokenProvider;
	}

	public Mono<String> authenticate(Email email, String rawPassword) {
		return userRepository.findByEmail(email)
				.switchIfEmpty(Mono.defer(() -> Mono.error(
						new InvalidCredentialsException(DomainMessages.INVALID_CREDENTIALS))))
				.flatMap(user -> Mono.fromCallable(() -> passwordHasher.matches(rawPassword, user.passwordHash()))
						.subscribeOn(Schedulers.boundedElastic())
						.flatMap(matches -> Boolean.TRUE.equals(matches)
								? Mono.just(tokenProvider.generate(user))
								: Mono.error(new InvalidCredentialsException(DomainMessages.INVALID_CREDENTIALS))));
	}
}
