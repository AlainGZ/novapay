package co.com.novapay.r2dbc.account;

import co.com.novapay.model.account.Account;
import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.account.gateways.AccountRepository;
import co.com.novapay.model.shared.DomainMessages;
import co.com.novapay.model.shared.OptimisticLockConflictException;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
@Repository
public class AccountR2dbcAdapter implements AccountRepository {

	private final AccountDataRepository repository;
	private final DatabaseClient databaseClient;

	public AccountR2dbcAdapter(AccountDataRepository repository, DatabaseClient databaseClient){
		this.repository = repository;
		this.databaseClient = databaseClient;
	}

	@Override
	public Mono<Account> save(Account account){
		return account.version() == 0L ? insert(account) : updateWithOptimisticLock(account);
	}

	private Mono<Account> insert(Account account){
		return databaseClient.sql("""
				INSERT INTO accounts (id, account_number, user_id, balance, currency, version)
				VALUES (:id, :accountNumber, :userId, :balance, :currency, :version)""")
				.bind("id", account.id().value())
				.bind("accountNumber", account.accountNumber())
				.bind("userId", account.owner().value())
				.bind("balance", account.balance().amount())
				.bind("currency", account.balance().currency().getCurrencyCode())
				.bind("version", account.version())
				.fetch().rowsUpdated()
				.thenReturn(account);
	}

	private Mono<Account> updateWithOptimisticLock(Account account){
		long expectedVersion = account.version() - 1;
		return databaseClient.sql("""
				UPDATE accounts
				   SET balance = :balance, currency = :currency, version = :newVersion
				 WHERE id = :id AND version = :expectedVersion
				""")
				.bind("balance", account.balance().amount())
				.bind("currency", account.balance().currency().getCurrencyCode())
				.bind("newVersion", account.version())
				.bind("id", account.id().value())
				.bind("expectedVersion", expectedVersion)
				.fetch().rowsUpdated()
				.flatMap( rows -> rows == 0L
						? Mono.error(new OptimisticLockConflictException(DomainMessages.CONCURRENCY_CONFLICT.formatted(account.id().value())))
						: Mono.just(account));
	}

	@Override
	public Mono<Account> findById(AccountId id){
		return repository.findById(id.value()).map(AccountMapper::toDomain);
	}

	@Override
	public Mono<Boolean> existById(AccountId id){
		return repository.existsById(id.value());
	}

}
