package co.com.novapay.r2dbc.transaction;

import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.transaction.Transaction;
import co.com.novapay.model.transaction.TransactionId;
import co.com.novapay.model.transaction.TransactionStatus;
import co.com.novapay.model.transaction.TransactionType;

import java.time.ZoneOffset;
import java.util.Currency;

public final class TransactionMapper {

	private TransactionMapper (){}

	public static TransactionData toData(Transaction t){
		return new TransactionData(
				t.id().value(),
				t.source() == null ? null : t.source().value(),
				t.destination() == null ? null : t.destination().value(),
				t.type().name(),
				t.amount().amount(),
				t.amount().currency().getCurrencyCode(),
				t.status().name(),
				t.createdAt().atOffset(ZoneOffset.UTC)
		);
	}

	public static Transaction toDomain(TransactionData d){
		return Transaction.rehydrate(
				new TransactionId(d.id()),
				d.sourceAccountId() == null ? null : new AccountId(d.sourceAccountId()),
				d.destinationAccountId() == null ? null : new AccountId(d.destinationAccountId()),
				TransactionType.valueOf(d.type()),
				Money.of(d.amount(), Currency.getInstance(d.currency())),
				TransactionStatus.valueOf(d.status()),
				d.createdAt().toInstant()
		);
	}
}
