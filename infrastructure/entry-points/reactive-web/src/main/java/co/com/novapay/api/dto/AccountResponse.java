package co.com.novapay.api.dto;

import co.com.novapay.model.account.Account;

import java.math.BigDecimal;

public record AccountResponse (String id, String accountNumber, BigDecimal balance, String currency, long version){

	public static AccountResponse from(Account a){
		return new AccountResponse(
				a.id().value().toString(),
				a.accountNumber(),
				a.balance().amount(),
				a.balance().currency().getCurrencyCode(),
				a.version()
		);
	}

}
