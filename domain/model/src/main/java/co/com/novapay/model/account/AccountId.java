package co.com.novapay.model.account;

import co.com.novapay.model.shared.DomainMessages;

import java.util.Objects;
import java.util.UUID;

public record AccountId(UUID value){
	public AccountId {
		Objects.requireNonNull(value, DomainMessages.NULL_ACCOUNT_ID);
	}
	public static AccountId newId() {
		return new AccountId(UUID.randomUUID());
	}
	public static AccountId of(String value) {
		return new AccountId(UUID.fromString(value));
	}
}
