package co.com.novapay.r2dbc.account;

import co.com.novapay.model.account.Account;
import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.user.UserId;

import java.util.Currency;

public final class AccountMapper {

	private AccountMapper(){}

	public static Account toDomain(AccountData d){
		return Account.rehydrate(
				new AccountId(d.id()),
				d.accountNumber(),
				new UserId(d.userId()),
				Money.of(d.balance(), Currency.getInstance(d.currency())),
				d.version());

	}

}
