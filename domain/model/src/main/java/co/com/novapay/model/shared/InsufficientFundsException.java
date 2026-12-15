package co.com.novapay.model.shared;

public class InsufficientFundsException extends DomainException{
	public InsufficientFundsException(String message){
		super(message);
	}
}
