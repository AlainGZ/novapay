package co.com.novapay.api.transaction;

import co.com.novapay.api.dto.TransferRequest;
import co.com.novapay.api.dto.TransferResponse;
import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.shared.Money;
import co.com.novapay.usecase.transaction.TransferUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.Currency;

@Component
public class TransferHandler {

	private final TransferUseCase transfer;

	public TransferHandler(TransferUseCase transfer){
		this.transfer = transfer;
	}

	public Mono<ServerResponse> transfer(ServerRequest request){
		return request.bodyToMono(TransferRequest.class)
				.flatMap(body -> transfer.transfer(
						AccountId.of(body.sourceId()),
						AccountId.of(body.destinationId()),
						Money.of(body.amount(), Currency.getInstance(body.currency()))))
				.flatMap(tx -> ServerResponse.status(HttpStatus.CREATED).bodyValue(TransferResponse.from(tx)));
	}

}
