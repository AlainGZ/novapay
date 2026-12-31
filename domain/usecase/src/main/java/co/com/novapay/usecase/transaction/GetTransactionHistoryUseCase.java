package co.com.novapay.usecase.transaction;

import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.transaction.Transaction;
import co.com.novapay.model.transaction.gateways.AuditLogGateway;
import reactor.core.publisher.Flux;

public class GetTransactionHistoryUseCase {

	private final AuditLogGateway auditLog;

	public GetTransactionHistoryUseCase(AuditLogGateway auditLog) {
		this.auditLog = auditLog;
	}

	public Flux<Transaction> history(AccountId accountId) {
		return auditLog.findByAccount(accountId);
	}

}
