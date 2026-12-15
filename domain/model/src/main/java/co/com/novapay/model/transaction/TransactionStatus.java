package co.com.novapay.model.transaction;

public enum TransactionStatus {
	PENDING,
	COMPLETED,
	REJECTED;

	public boolean canTransitionTo(TransactionStatus target){
		return this == PENDING && (target == COMPLETED || target == REJECTED);
	}
}
