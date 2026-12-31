package co.com.novapay.config;

import co.com.novapay.model.account.gateways.AccountRepository;
import co.com.novapay.model.shared.TransactionManager;
import co.com.novapay.model.transaction.gateways.AuditLogGateway;
import co.com.novapay.model.transaction.gateways.TransactionRepository;
import co.com.novapay.model.user.gateways.PasswordHasher;
import co.com.novapay.model.user.gateways.TokenProvider;
import co.com.novapay.model.user.gateways.UserRepository;
import co.com.novapay.usecase.account.CreateAccountUseCase;
import co.com.novapay.usecase.account.DepositUseCase;
import co.com.novapay.usecase.account.GetAccountUseCase;
import co.com.novapay.usecase.account.WithdrawUseCase;
import co.com.novapay.usecase.auth.AuthenticateUseCase;
import co.com.novapay.usecase.auth.RegisterUseCase;
import co.com.novapay.usecase.transaction.GetTransactionHistoryUseCase;
import co.com.novapay.usecase.transaction.TransferUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

	@Bean
	public CreateAccountUseCase createAccountUseCase(AccountRepository accountRepository) {
		return new CreateAccountUseCase(accountRepository);
	}

	@Bean
	public GetAccountUseCase getAccountUseCase(AccountRepository accountRepository) {
		return new GetAccountUseCase(accountRepository);
	}

	@Bean
	public DepositUseCase depositUseCase(AccountRepository accountRepository) {
		return new DepositUseCase(accountRepository);
	}

	@Bean
	public WithdrawUseCase withdrawUseCase(AccountRepository accountRepository) {
		return new WithdrawUseCase(accountRepository);
	}

	@Bean
	public TransferUseCase transferUseCase(AccountRepository accountRepository,
										   TransactionRepository transactionRepository,
										   TransactionManager transactionManager,
										   AuditLogGateway auditLog) {
		return new TransferUseCase(accountRepository, transactionRepository, transactionManager, auditLog);
	}

	@Bean
	public GetTransactionHistoryUseCase getTransactionHistoryUseCase(AuditLogGateway auditLog){
		return new GetTransactionHistoryUseCase(auditLog);
	}

	@Bean
	public RegisterUseCase registerUseCase(UserRepository userRepository, PasswordHasher passwordHasher){
		return new RegisterUseCase(userRepository, passwordHasher);
	}

	@Bean
	public AuthenticateUseCase authenticateUseCase(UserRepository userRepository, PasswordHasher passwordHasher, TokenProvider tokenProvider){
		return new AuthenticateUseCase(userRepository, passwordHasher, tokenProvider);
	}

}
