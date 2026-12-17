package co.com.novapay.model.shared;

public class EmailAlreadyUsedException extends DomainException{
	public EmailAlreadyUsedException(String message) {
		super(message);
	}
}
