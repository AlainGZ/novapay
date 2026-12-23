package co.com.novapay.security;

import co.com.novapay.model.user.Email;
import co.com.novapay.model.user.Role;
import co.com.novapay.model.user.User;
import co.com.novapay.model.user.UserId;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class JwtTokenProviderTest {
	@Test
	void generaYValidaUnTokenConSubjectYRol() {
		JwtTokenProvider provider =
				new JwtTokenProvider("dev-secret-cambia-esto-0123456789-0123456789", 60);
		UserId id = UserId.newId();
		User user = User.rehydrate(id, Email.of("a@b.com"), "HASH", Role.CLIENTE);

		String token = provider.generate(user);
		Claims claims = provider.parse(token);   // valida firma + expiración

		assertThat(claims.getSubject()).isEqualTo(id.value().toString());
		assertThat(claims.get("role", String.class)).isEqualTo("CLIENTE");
	}
}
