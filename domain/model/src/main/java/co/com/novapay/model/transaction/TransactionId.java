package co.com.novapay.model.transaction;

import co.com.novapay.model.shared.DomainMessages;

import java.util.Objects;
import java.util.UUID;

public record TransactionId(UUID value) {
	public TransactionId {
		Objects.requireNonNull(value, DomainMessages.NULL_TRANSACTION_ID);
	}
	public static TransactionId newId(){
		return new TransactionId(UUID.randomUUID());
	}
	public static TransactionId of(String value){
		return new TransactionId(UUID.fromString(value));
	}
}
