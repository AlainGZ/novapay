package co.com.novapay.security;

import co.com.novapay.model.user.Email;
import co.com.novapay.model.user.Role;
import co.com.novapay.model.user.User;
import co.com.novapay.model.user.UserId;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.web.server.WebFilterChain;
import reactor.test.StepVerifier;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

public class JwtAuthenticationFilterTest {

	private static final String SECRET = "dev-secret-jwt-constante-0213486639-0173456624";
	private final JwtTokenProvider tokenProvider = new JwtTokenProvider(SECRET, 60);
	private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(tokenProvider);

	@Test
	void conTokenValidoPoblaLaAutenticacion() {
		UserId id = UserId.newId();
		String token = tokenProvider.generate(User.rehydrate(id, Email.of("a@b.com"), "HASH", Role.CLIENTE));
		MockServerWebExchange exchange = MockServerWebExchange.from(
				MockServerHttpRequest.get("/accounts/x")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token).build());


		AtomicReference<String> principal = new AtomicReference<>();
		WebFilterChain chain = ex -> ReactiveSecurityContextHolder.getContext()
				.doOnNext(ctx -> principal.set(ctx.getAuthentication().getName()))
				.then();

		StepVerifier.create(filter.filter(exchange, chain)).verifyComplete();
		assertThat(principal.get()).isEqualTo(id.value().toString());
	}

	@Test
	void sinTokenNoPoblaAutenticacion() {
		MockServerWebExchange exchange = MockServerWebExchange.from(
				MockServerHttpRequest.get("/accounts/x").build());

		AtomicBoolean hadAuth = new AtomicBoolean(false);
		WebFilterChain chain = ex -> ReactiveSecurityContextHolder.getContext()
				.doOnNext(ctx -> hadAuth.set(true))
				.then();

		StepVerifier.create(filter.filter(exchange, chain)).verifyComplete();
		assertThat(hadAuth.get()).isFalse();
	}

	@Test
	void conTokenInvalidoNoPoblaAutenticacion() {
		MockServerWebExchange exchange = MockServerWebExchange.from(
				MockServerHttpRequest.get("/accounts/x")
						.header(HttpHeaders.AUTHORIZATION, "Bearer token-basura").build());

		AtomicBoolean hadAuth = new AtomicBoolean(false);
		WebFilterChain chain = ex -> ReactiveSecurityContextHolder.getContext()
				.doOnNext(ctx -> hadAuth.set(true))
				.then();

		StepVerifier.create(filter.filter(exchange, chain)).verifyComplete();
		assertThat(hadAuth.get()).isFalse();
	}
}
