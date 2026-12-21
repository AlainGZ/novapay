package co.com.novapay.model.user;

import co.com.novapay.model.shared.DomainMessages;
import co.com.novapay.model.shared.InvalidEmailException;

import java.util.Objects;
import java.util.regex.Pattern;

public record Email(String value) {

	private static final Pattern PATTERN = Pattern.compile("^[\\\\w.+-]+@[\\\\w-]+\\\\.[\\\\w.-]+$");

	public Email {
		Objects.requireNonNull(value, DomainMessages.NULL_EMAIL);
		value = value.trim().toLowerCase();
		if (!PATTERN.matcher(value).matches()){
			throw new InvalidEmailException(DomainMessages.INVALID_EMAIL.formatted(value));
		}
	}

	public static Email of(String value){
		return new Email(value);
	}
}