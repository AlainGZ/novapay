package co.com.novapay.r2dbc.transaction;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Table("transactions")
public record TransactionData(
		@Id
		UUID id,

		@Column("source_account_id")
		UUID sourceAccountId,

		@Column("destination_account_id")
		UUID destinationAccountId,

		String type,

		BigDecimal amount,

		String currency,

		String status,

		@Column("created_at")
		OffsetDateTime createdAt
) {
}
