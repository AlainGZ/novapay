package co.com.novapay.r2dbc.shared;

import co.com.novapay.model.shared.TransactionManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.ReactiveTransactionManager;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

@Component
public class R2dbcTransactionManagerAdapter implements TransactionManager {

	public final TransactionalOperator transactionalOperator;

	public R2dbcTransactionManagerAdapter(ReactiveTransactionManager reactiveTransactionManager){
		this.transactionalOperator = TransactionalOperator.create(reactiveTransactionManager);
	}

	@Override
	public <T>Mono<T> executeInTransaction(Mono<T> action){
		return transactionalOperator.transactional(action);
	}
}
