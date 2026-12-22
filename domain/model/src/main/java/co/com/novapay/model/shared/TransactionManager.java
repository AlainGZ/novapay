package co.com.novapay.model.shared;

import reactor.core.publisher.Mono;

public interface TransactionManager {
	<T>Mono<T> executeInTransaction(Mono<T> action);
}
