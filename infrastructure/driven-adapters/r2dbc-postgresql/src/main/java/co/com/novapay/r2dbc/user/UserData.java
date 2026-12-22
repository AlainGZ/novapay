package co.com.novapay.r2dbc.user;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table("users")
public record UserData (
		@Id
		UUID id,

		String email,

		@Column("password_hash")
		String passwordHash,

		String role
) {
}
