package co.com.novapay.model.account.gateways;

import co.com.novapay.model.account.Account;
import co.com.novapay.model.account.AccountId;
import reactor.core.publisher.Mono;

public interface AccountRepository {
	Mono<Account> save(Account account);
	Mono<Account> findById(AccountId id);
	Mono<Boolean> existById(AccountId id);
}
