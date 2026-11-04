package co.com.novapay.api.health;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Map;

@Component
public class HealthHandler {

	public Mono<ServerResponse> status(ServerRequest request){
		Map<String, Object> body = Map.of(
				"status", "UP",
				"service", "NovaPay",
				"timestamp", Instant.now().toString()
		);
		return ServerResponse.ok().bodyValue(body);
	}
}
