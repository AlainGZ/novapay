package co.com.novapay.security;

import co.com.novapay.model.user.User;
import co.com.novapay.model.user.gateways.TokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Component
public class JwtTokenProvider implements TokenProvider {

	private final SecretKey key;
	private final long expirationMinutes;

	public JwtTokenProvider(@Value( "${novapay.jwt.secret}") String secret,
							@Value("${novapay.jwt.expiration-minutes}") long expirationMinutes){
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.expirationMinutes = expirationMinutes;
	}

	@Override
	public String generate(User user){
		Instant now = Instant.now();
		return Jwts.builder()
				.subject(user.id().value().toString())
				.claim("role", user.role().name())
				.issuedAt(Date.from(now))
				.expiration(Date.from(now.plus(expirationMinutes, ChronoUnit.MINUTES)))
				.signWith(key)
				.compact();
	}

	public Claims parse(String token){
		return Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}

}
