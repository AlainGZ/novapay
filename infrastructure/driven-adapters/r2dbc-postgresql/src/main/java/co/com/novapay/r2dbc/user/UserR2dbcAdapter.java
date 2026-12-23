package co.com.novapay.r2dbc.user;

import co.com.novapay.model.user.Email;
import co.com.novapay.model.user.User;
import co.com.novapay.model.user.gateways.UserRepository;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class UserR2dbcAdapter implements UserRepository {

	private final UserDataRepository repository;
	private final R2dbcEntityTemplate template;

	public UserR2dbcAdapter(UserDataRepository repository, R2dbcEntityTemplate template){
		this.repository = repository;
		this.template = template;
	}

	@Override
	public Mono<User> save(User user){
		return template.insert(UserMapper.toData(user)).map(UserMapper::toDomain);
	}

	@Override
	public Mono<User> findByEmail(Email email){
		return repository.findByEmail(email.value()).map(UserMapper::toDomain);
	}

	@Override
	public Mono<Boolean> existsByEmail(Email email){
		return repository.existsByEmail(email.value());
	}
}
