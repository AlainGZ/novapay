package co.com.novapay.model.shared;

public class InvalidMoneyException extends DomainException{
	public InvalidMoneyException(String message){
		super(message);
	}
}
