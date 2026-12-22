package co.com.novapay.usecase.account;

import co.com.novapay.model.account.Account;
import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.account.gateways.AccountRepository;
import co.com.novapay.model.shared.DomainMessages;
import co.com.novapay.model.shared.EntityNotFoundException;
import reactor.core.publisher.Mono;

public class GetAccountUseCase {

	private final AccountRepository accountRepository;

	public GetAccountUseCase(AccountRepository accountRepository){
		this.accountRepository = accountRepository;
	}

	public Mono<Account> getById(AccountId id){
		return accountRepository.findById(id)
				.switchIfEmpty(Mono.defer(() -> Mono.error(new EntityNotFoundException(DomainMessages.ACCOUNT_NOT_FOUND.formatted(id.value())))));
	}
}
