package co.com.novapay.api.dto;

import java.math.BigDecimal;

public record AmountRequest(BigDecimal amount, String currency) {
}
