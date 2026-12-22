package co.com.novapay.api.dto;

import co.com.novapay.model.transaction.Transaction;

import java.math.BigDecimal;

public record TransferResponse(String transactionId, String status, BigDecimal amount, String currency) {

	public static TransferResponse from(Transaction t){
		return new TransferResponse(
				t.id().value().toString(),
				t.status().name(),
				t.amount().amount(),
				t.amount().currency().getCurrencyCode()
		);
	}

}
