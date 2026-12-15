package co.com.novapay.model.shared;

public abstract class DomainException extends RuntimeException{
	protected DomainException(String message) {
		super(message);
	}
}
