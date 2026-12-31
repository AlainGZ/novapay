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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class ApiExceptionFilter implements HandlerFilterFunction<ServerResponse, ServerResponse> {

	private static final Logger log = LoggerFactory.getLogger(ApiExceptionFilter.class);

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

		if(status.is5xxServerError()){
			log.error("Error no controlado procesando la peticion", ex);
		}

		String message = status == HttpStatus.INTERNAL_SERVER_ERROR ? "Error Interno" : ex.getMessage();
		return ServerResponse.status(status).bodyValue(new ApiError(status.getReasonPhrase(), message));
	}


}
