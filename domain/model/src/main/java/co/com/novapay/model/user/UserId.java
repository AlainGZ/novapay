package co.com.novapay.model.user;

import co.com.novapay.model.shared.DomainMessages;

import java.util.Objects;
import java.util.UUID;

public record UserId(UUID value) {
	public UserId {
		Objects.requireNonNull(value, DomainMessages.NULL_USER_ID);
	}
	public static UserId newId(){
		return new UserId(UUID.randomUUID());
	}
	public static UserId of(String value){
		return new UserId(UUID.fromString(value));
	}
}
