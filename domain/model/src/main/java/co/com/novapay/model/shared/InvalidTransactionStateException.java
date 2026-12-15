package co.com.novapay.model.shared;

public class InvalidTransactionStateException extends DomainException {
	public InvalidTransactionStateException(String message) {
		super(message);
	}
}
