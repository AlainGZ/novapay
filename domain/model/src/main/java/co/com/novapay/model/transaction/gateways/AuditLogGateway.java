package co.com.novapay.model.transaction.gateways;

import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.transaction.Transaction;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface AuditLogGateway {
	Mono<Void> record(Transaction transaction);
	Flux<Transaction> findByAccount(AccountId accountId);
}
