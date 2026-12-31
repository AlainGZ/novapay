package co.com.novapay.api;

import co.com.novapay.api.account.AccountHandler;
import co.com.novapay.api.auth.AuthHandler;
import co.com.novapay.api.error.ApiExceptionFilter;
import co.com.novapay.api.transaction.TransferHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class ApiRouter {

	@Bean
	public RouterFunction<ServerResponse> apiRoutes(AuthHandler auth, AccountHandler account, TransferHandler transfer, ApiExceptionFilter errorFilter){
		return route()
				.POST("/auth/register", auth::register)
				.POST("/auth/login", auth::login)
				.POST("/accounts", account::create)
				.GET("/accounts/{id}", account::getById)
				.GET("/accounts/{id}/transactions", account::history)
				.POST("/accounts/{id}/deposits", account::deposit)
				.POST("/accounts/{id}/withdrawals", account::withdraw)
				.POST("/transfers", transfer::transfer)
				.filter(errorFilter)
				.build();
	}

}
