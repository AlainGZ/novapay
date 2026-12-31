package co.com.novapay.api.account;

import co.com.novapay.api.dto.AccountResponse;
import co.com.novapay.api.dto.AmountRequest;
import co.com.novapay.api.dto.CreateAccountRequest;
import co.com.novapay.api.dto.MovementResponse;
import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.user.UserId;
import co.com.novapay.usecase.account.CreateAccountUseCase;
import co.com.novapay.usecase.account.DepositUseCase;
import co.com.novapay.usecase.account.GetAccountUseCase;
import co.com.novapay.usecase.account.WithdrawUseCase;
import co.com.novapay.usecase.transaction.GetTransactionHistoryUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Currency;

@Component
public class AccountHandler {

	private final CreateAccountUseCase createAccount;
	private final GetAccountUseCase getAccount;
	private final DepositUseCase deposit;
	private final WithdrawUseCase withdraw;
	private final GetTransactionHistoryUseCase getHistory;

	public AccountHandler(CreateAccountUseCase createAccount, GetAccountUseCase getAccount,
						  DepositUseCase deposit, WithdrawUseCase withdraw,
						  GetTransactionHistoryUseCase getHistory) {
		this.createAccount = createAccount;
		this.getAccount = getAccount;
		this.deposit = deposit;
		this.withdraw = withdraw;
		this.getHistory = getHistory;
	}

	public Mono<ServerResponse> create(ServerRequest request) {
		return request.principal()
				.map(principal -> UserId.of(principal.getName()))
				.flatMap(owner -> request.bodyToMono(CreateAccountRequest.class)
						.flatMap(body -> createAccount.create(owner, Currency.getInstance(body.currency()))))
				.flatMap(account -> ServerResponse.status(HttpStatus.CREATED).bodyValue(AccountResponse.from(account)));
	}

	public Mono<ServerResponse> getById(ServerRequest request) {
		AccountId id = AccountId.of(request.pathVariable("id"));
		return getAccount.getById(id)
				.flatMap(account -> ServerResponse.ok().bodyValue(AccountResponse.from(account)));
	}

	public Mono<ServerResponse> deposit(ServerRequest request) {
		AccountId id = AccountId.of(request.pathVariable("id"));
		return request.bodyToMono(AmountRequest.class)
				.flatMap(body -> deposit.deposit(id, toMoney(body)))
				.flatMap(account -> ServerResponse.ok().bodyValue(AccountResponse.from(account)));
	}

	public Mono<ServerResponse> withdraw(ServerRequest request) {
		AccountId id = AccountId.of(request.pathVariable("id"));
		return request.bodyToMono(AmountRequest.class)
				.flatMap(body -> withdraw.withdraw(id, toMoney(body)))
				.flatMap(account -> ServerResponse.ok().bodyValue(AccountResponse.from(account)));
	}

	public Mono<ServerResponse> history(ServerRequest request) {
		AccountId id = AccountId.of(request.pathVariable("id"));
		Flux<MovementResponse> movements = getHistory.history(id).map(MovementResponse::from);
		return ServerResponse.ok().body(movements, MovementResponse.class);
	}

	private Money toMoney(AmountRequest body) {
		return Money.of(body.amount(), Currency.getInstance(body.currency()));
	}
}