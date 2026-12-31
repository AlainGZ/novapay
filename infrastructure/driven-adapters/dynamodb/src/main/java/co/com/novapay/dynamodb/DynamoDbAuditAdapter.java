package co.com.novapay.dynamodb;

import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.transaction.Transaction;
import co.com.novapay.model.transaction.gateways.AuditLogGateway;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class DynamoDbAuditAdapter implements AuditLogGateway {

	private final DynamoDbAsyncTable<AuditItem> table;

	public DynamoDbAuditAdapter(DynamoDbAsyncTable<AuditItem> table){
		this.table = table;
	}

	@Override
	public Mono<Void> record(Transaction transaction){
		return Flux.fromIterable(AuditMapper.toItems(transaction))
				.flatMap(item -> Mono.fromFuture(table.putItem(item)))
				.then();
	}

	@Override
	public Flux<Transaction> findByAccount(AccountId accountId) {
		QueryConditional byAccount = QueryConditional.keyEqualTo(
				Key.builder().partitionValue(accountId.value().toString()).build());
		return Flux.from(table.query(r -> r.queryConditional(byAccount)).items())
				.map(AuditMapper::toDomain);
	}


}
