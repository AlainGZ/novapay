package co.com.novapay.model.shared;

public class OptimisticLockConflictException extends DomainException {
	public OptimisticLockConflictException(String message) {
		super(message);
	}
}
