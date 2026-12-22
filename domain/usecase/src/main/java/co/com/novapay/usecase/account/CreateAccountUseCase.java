package co.com.novapay.usecase.account;

import co.com.novapay.model.account.Account;
import co.com.novapay.model.account.gateways.AccountRepository;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.user.UserId;
import reactor.core.publisher.Mono;

import java.util.Currency;
import java.util.UUID;

public class CreateAccountUseCase {

	private final AccountRepository accountRepository;

	public CreateAccountUseCase(AccountRepository accountRepository){
		this.accountRepository = accountRepository;
	}

	public Mono<Account> create(UserId owner, Currency currency){
		Account account = Account.open(generateAccountNumber(), owner, Money.zero(currency));
		return accountRepository.save(account);
	}

	private String generateAccountNumber(){
		return "ACC-" + UUID.randomUUID().toString().replace("-","").substring(0, 16).toUpperCase();
	}

}
