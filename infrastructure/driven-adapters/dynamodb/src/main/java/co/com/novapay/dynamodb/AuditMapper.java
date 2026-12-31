package co.com.novapay.dynamodb;

import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.transaction.Transaction;
import co.com.novapay.model.transaction.TransactionId;
import co.com.novapay.model.transaction.TransactionStatus;
import co.com.novapay.model.transaction.TransactionType;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class AuditMapper {

	private AuditMapper(){}

	public static List<AuditItem> toItems(Transaction tx){
		List<AuditItem> items = new ArrayList<>();
		if (tx.source() != null) items.add(item(tx.source().value().toString(), tx));
		if (tx.destination() != null) items.add(item(tx.destination().value().toString(), tx));
		return items;
	}

	private static AuditItem item(String accountId, Transaction tx){
		AuditItem it = new AuditItem();
		it.setAccountId(accountId);
		it.setSortKey(tx.createdAt().toString() + "#" + tx.id().value());
		it.setTransactionId(tx.id().value().toString());
		it.setSourceAccountId(tx.source() == null ? null : tx.source().value().toString());
		it.setDestinationAccountId(tx.destination() == null ? null : tx.destination().value().toString());
		it.setType(tx.type().name());
		it.setAmount(tx.amount().amount().toPlainString());
		it.setCurrency(tx.amount().currency().getCurrencyCode());
		it.setStatus(tx.status().name());
		it.setCreatedAt(tx.createdAt().toString());
		return it;
	}

	public static Transaction toDomain(AuditItem it){
		return Transaction.rehydrate(
				TransactionId.of(it.getAccountId()),
				it.getSourceAccountId() == null ? null : AccountId.of(it.getSourceAccountId()),
				it.getDestinationAccountId() == null ? null : AccountId.of(it.getDestinationAccountId()),
				TransactionType.valueOf(it.getType()),
				Money.of(it.getAmount(), it.getCurrency()),
				TransactionStatus.valueOf(it.getStatus()),
				Instant.parse(it.getCreatedAt())
		);
	}
}
