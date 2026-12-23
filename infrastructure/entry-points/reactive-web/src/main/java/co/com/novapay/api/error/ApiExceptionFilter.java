package co.com.novapay.api.error;

import co.com.novapay.api.dto.ApiError;
import co.com.novapay.model.shared.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.HandlerFilterFunction;
import org.springframework.web.reactive.function.server.HandlerFunction;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
public class ApiExceptionFilter implements HandlerFilterFunction<ServerResponse, ServerResponse> {

	@Override
	public Mono<ServerResponse> filter(ServerRequest request, HandlerFunction<ServerResponse> next){
		return next.handle(request).onErrorResume(this::toResponse);
	}

	private Mono<ServerResponse> toResponse(Throwable ex){
		HttpStatus status = switch (ex){
			case EntityNotFoundException e -> HttpStatus.NOT_FOUND;
			case InsufficientFundsException e -> HttpStatus.UNPROCESSABLE_ENTITY;
			case OptimisticLockConflictException e -> HttpStatus.CONFLICT;
			case EmailAlreadyUsedException e -> HttpStatus.CONFLICT;
			case InvalidCredentialsException e -> HttpStatus.UNAUTHORIZED;
			case DomainException e -> HttpStatus.BAD_REQUEST;
			case IllegalArgumentException e -> HttpStatus.BAD_REQUEST;
			default -> HttpStatus.INTERNAL_SERVER_ERROR;
		};

		String message = status == HttpStatus.INTERNAL_SERVER_ERROR ? "Error Interno" : ex.getMessage();
		return ServerResponse.status(status).bodyValue(new ApiError(status.getReasonPhrase(), message));
	}


}
