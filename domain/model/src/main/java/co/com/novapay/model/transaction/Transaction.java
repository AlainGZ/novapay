package co.com.novapay.model.transaction;

import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.shared.DomainMessages;
import co.com.novapay.model.shared.InvalidTransactionStateException;
import co.com.novapay.model.shared.Money;

import java.time.Instant;
import java.util.Objects;

public final class Transaction {

	private final TransactionId id;
	private final AccountId source;
	private final AccountId destination;
	private final TransactionType type;
	private final Money amount;
	private final TransactionStatus status;
	private final Instant createdAt;

	private Transaction(TransactionId id, AccountId source, AccountId destination,
						TransactionType type, Money amount, TransactionStatus status, Instant createdAt){
		this.id = Objects.requireNonNull(id, DomainMessages.NULL_TRANSACTION_ID);
		this.type = Objects.requireNonNull(type, DomainMessages.NULL_TX_TYPE);
		this.amount = Objects.requireNonNull(amount, DomainMessages.NULL_TX_AMOUNT);
		this.status = Objects.requireNonNull(status, DomainMessages.NULL_TX_STATUS);
		this.createdAt = Objects.requireNonNull(createdAt, DomainMessages.NULL_TX_STATUS);
		this.source = source;
		this.destination = destination;
	}

	public static Transaction transfer(AccountId source, AccountId destination, Money amount){
		Objects.requireNonNull(source, DomainMessages.NULL_ACCOUNT_ID);
		Objects.requireNonNull(destination, DomainMessages.NULL_ACCOUNT_ID);
		if (source.equals(destination)){
			throw new InvalidTransactionStateException(DomainMessages.SELF_TRANSFER);
		}
		return new Transaction(TransactionId.newId(), source, destination, TransactionType.TRANSFER, amount, TransactionStatus.PENDING, Instant.now());
	}

	public static Transaction deposit(AccountId destination, Money amount){
		Objects.requireNonNull(destination, DomainMessages.NULL_ACCOUNT_ID);
		return new Transaction(TransactionId.newId(), null, destination, TransactionType.DEPOSIT, amount, TransactionStatus.PENDING, Instant.now());
	}

	public static Transaction withdrawal(AccountId source, Money amount){
		Objects.requireNonNull(source, DomainMessages.NULL_ACCOUNT_ID);
		return new Transaction(TransactionId.newId(), source, null, TransactionType.WITHDRAWAL, amount, TransactionStatus.PENDING, Instant.now());
	}

	public static Transaction rehydrate(TransactionId id, AccountId source, AccountId destination,
										TransactionType type, Money amount, TransactionStatus status, Instant createdAt){
		return new Transaction(id, source, destination, type, amount, status, createdAt);
	}

	public Transaction complete(){
		return changeStatus(TransactionStatus.COMPLETED);
	}

	public Transaction reject(){
		return changeStatus(TransactionStatus.REJECTED);
	}

	private Transaction changeStatus(TransactionStatus target){
		if (!this.status.canTransitionTo(target)){
			throw new InvalidTransactionStateException(DomainMessages.INVALID_STATUS_CHANGE.formatted(this.status, target));
		}
		return new Transaction(id, source, destination, type, amount, target, createdAt);
	}

	public TransactionId id() {return id;}
	public AccountId source() {return source;}
	public AccountId destination() {return destination;}
	public TransactionType type() {return type;}
	public Money amount() {return amount;}
	public TransactionStatus status() {return status;}
	public Instant createdAt() {return createdAt;}

}
