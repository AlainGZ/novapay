package co.com.novapay.model.account;

import co.com.novapay.model.shared.DomainMessages;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.user.UserId;

import java.util.Objects;

public final class Account {

	private final AccountId id;
	private final String accountNumber;
	private final UserId owner;
	private final Money balance;
	private final long version;

	private Account(AccountId id, String accountNumber, UserId owner, Money balance, long version){
		this.id = Objects.requireNonNull(id, DomainMessages.NULL_ACCOUNT_ID);
		this.accountNumber = Objects.requireNonNull(accountNumber, DomainMessages.NULL_ACCOUNT_NUMBER);
		this.owner = Objects.requireNonNull(owner, DomainMessages.NULL_OWNER);
		this.balance = Objects.requireNonNull(balance, DomainMessages.NULL_BALANCE);
		this.version = version;
	}

	public static Account open(String accountNumber, UserId owner, Money initialBalance){
		return new Account(AccountId.newId(), accountNumber, owner, initialBalance, 0L);
	}

	public static Account rehydrate(AccountId id, String accountNumber, UserId owner, Money balance, long version){
		return new Account(id, accountNumber, owner, balance, version);
	}

	public Account deposit(Money amount){
		requirePositive(amount, DomainMessages.DEPOSIT_NOT_POSITIVE);
		return withBalance(this.balance.add(amount));
	}

	public Account withdraw(Money amount) {
		requirePositive(amount, DomainMessages.WITHDRAW_NOT_POSITIVE);
		return withBalance(this.balance.subtract(amount));
	}

	private Account withBalance(Money newBalance) {
		return new Account(this.id, this.accountNumber, this.owner, newBalance, this.version + 1);
	}

	private void requirePositive(Money amount, String message){
		Objects.requireNonNull(amount, DomainMessages.NULL_BALANCE);
		if (!amount.isPositive()){
			throw new IllegalArgumentException(message);
		}
	}

	public AccountId id(){return id;}
	public String accountNumber(){return accountNumber;}
	public UserId owner(){return owner;}
	public Money balance(){return balance;}
	public long version(){return version;}

}
