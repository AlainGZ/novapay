package co.com.novapay.api.dto;

import java.math.BigDecimal;

public record TransferRequest (String sourceId, String destinationId, BigDecimal amount, String currency){
}
