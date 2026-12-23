package co.com.novapay.model.user.gateways;

import co.com.novapay.model.user.Email;
import co.com.novapay.model.user.User;
import reactor.core.publisher.Mono;

public interface UserRepository {
	Mono<User> save(User user);
	Mono<User> findByEmail(Email email);
	Mono<Boolean> existsByEmail(Email email);
}
