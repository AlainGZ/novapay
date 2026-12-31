package co.com.novapay.api.dto;

import co.com.novapay.model.transaction.Transaction;

import java.math.BigDecimal;

public record MovementResponse(String transactionId, String type, String status,
							   BigDecimal amount, String currency,
							   String sourceAccountId, String destinationAccountId, String createdAt) {

	public static MovementResponse from(Transaction t){
		return new MovementResponse(
				t.id().value().toString(),
				t.type().name(),
				t.status().name(),
				t.amount().amount(),
				t.amount().currency().getCurrencyCode(),
				t.source() == null ? null : t.source().value().toString(),
				t.destination() == null ? null : t.destination().value().toString(),
				t.createdAt().toString());
	}

}
