package co.com.novapay.model.shared;

public class InvalidEmailException extends DomainException {
	public InvalidEmailException(String message) {
		super(message);
	}
}
