package co.com.novapay.api.auth;

import co.com.novapay.api.auth.AuthDtos.LoginRequest;
import co.com.novapay.api.auth.AuthDtos.RegisterRequest;
import co.com.novapay.api.auth.AuthDtos.TokenResponse;
import co.com.novapay.api.auth.AuthDtos.UserResponse;
import co.com.novapay.model.user.Email;
import co.com.novapay.usecase.auth.AuthenticateUseCase;
import co.com.novapay.usecase.auth.RegisterUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
public class AuthHandler {

	private final RegisterUseCase register;
	private final AuthenticateUseCase authenticate;

	public AuthHandler(RegisterUseCase register, AuthenticateUseCase authenticate) {
		this.register = register;
		this.authenticate = authenticate;
	}

	public Mono<ServerResponse> register(ServerRequest request) {
		return request.bodyToMono(RegisterRequest.class)
				.flatMap(body -> register.register(Email.of(body.email()), body.password()))
				.flatMap(user -> ServerResponse.status(HttpStatus.CREATED).bodyValue(UserResponse.from(user)));
	}

	public Mono<ServerResponse> login(ServerRequest request) {
		return request.bodyToMono(LoginRequest.class)
				.flatMap(body -> authenticate.authenticate(Email.of(body.email()), body.password()))
				.flatMap(token -> ServerResponse.ok().bodyValue(new TokenResponse(token, "Bearer")));
	}

}
