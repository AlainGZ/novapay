package co.com.novapay.model.shared;

public class InvalidCredentialsException extends DomainException {
	public InvalidCredentialsException(String message) {
		super(message);
	}
}
