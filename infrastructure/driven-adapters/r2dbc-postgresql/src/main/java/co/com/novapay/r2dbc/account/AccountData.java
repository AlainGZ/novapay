package co.com.novapay.r2dbc.account;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Table("accounts")
public record AccountData (
		@Id
		UUID id,

		@Column("account_number")
		String accountNumber,

		@Column("user_id")
		UUID userId,

		BigDecimal balance,

		String currency,

		long version
){
}
