package co.com.novapay.r2dbc.transaction;

import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.transaction.Transaction;
import co.com.novapay.model.transaction.gateways.TransactionRepository;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public class TransactionR2dbcAdapter implements TransactionRepository {

	private final TransactionDataRepository repository;
	private final R2dbcEntityTemplate template;

	public TransactionR2dbcAdapter(TransactionDataRepository repository, R2dbcEntityTemplate template){
		this.repository = repository;
		this.template = template;
	}

	@Override
	public Mono<Transaction> save(Transaction transaction){
		return template.insert(TransactionMapper.toData(transaction)).map(TransactionMapper::toDomain);
	}

	@Override
	public Flux<Transaction> findByAccountId(AccountId accountId){
		return repository.findByAccountId(accountId.value()).map(TransactionMapper::toDomain);
	}

}
