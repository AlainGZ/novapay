package co.com.novapay.model.shared;

public class EntityNotFoundException extends DomainException{
	public EntityNotFoundException(String message){
		super(message);
	}
}
