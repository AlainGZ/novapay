package co.com.novapay.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class JwtAuthenticationFilter implements WebFilter {

	private static final String BEARER = "Bearer ";
	private final JwtTokenProvider tokenProvider;

	public JwtAuthenticationFilter(JwtTokenProvider tokenProvider){
		this.tokenProvider = tokenProvider;
	}

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain){
		String header= exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
		if (header == null || !header.startsWith(BEARER)){
			return chain.filter(exchange);
		}

		try {
			Claims claims = tokenProvider.parse(header.substring(BEARER.length()));
			var authentication = new UsernamePasswordAuthenticationToken(
					claims.getSubject(),
					null,
					List.of(new SimpleGrantedAuthority("ROLE_" + claims.get("role", String.class))));
			return chain.filter(exchange)
					.contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication));
		} catch (JwtException e){
			return chain.filter(exchange);
		}
	}
}
