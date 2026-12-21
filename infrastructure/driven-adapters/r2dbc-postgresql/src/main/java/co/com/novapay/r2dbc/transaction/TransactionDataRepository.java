package co.com.novapay.r2dbc.transaction;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

import java.util.UUID;

public interface TransactionDataRepository extends ReactiveCrudRepository<TransactionData, UUID> {
	@Query("""
			SELECT * FROM transactions
			 WHERE source_account_id = :accountId OR destination_account_id = :accountId
			 ORDER BY created_at DESC
			""")
	Flux<TransactionData> findByAccountId(UUID accountId);
}
