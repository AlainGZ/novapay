package co.com.novapay.model.shared;

public class CurrencyMismatchException extends DomainException{
	public CurrencyMismatchException(String message){
		super(message);
	}
}
