package co.com.novapay.r2dbc.user;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface UserDataRepository extends ReactiveCrudRepository<UserData, UUID> {
	Mono<UserData> findByEmail(String email);
	Mono<Boolean> existsByEmail(String email);
}
