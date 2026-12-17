package co.com.novapay.usecase.account;

import co.com.novapay.model.account.Account;
import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.account.gateways.AccountRepository;
import co.com.novapay.model.shared.DomainMessages;
import co.com.novapay.model.shared.EntityNotFoundException;
import co.com.novapay.model.shared.Money;
import reactor.core.publisher.Mono;

public class WithdrawUseCase {

	public final AccountRepository accountRepository;

	public WithdrawUseCase(AccountRepository accountRepository){
		this.accountRepository = accountRepository;
	}

	public Mono<Account> withdraw(AccountId accountId, Money amount){
		return accountRepository.findById(accountId)
				.switchIfEmpty(Mono.defer(() -> Mono.error(new EntityNotFoundException(DomainMessages.ACCOUNT_NOT_FOUND.formatted(accountId.value())))))
				.map(account -> account.withdraw(amount))
				.flatMap(accountRepository::save);
	}
}
