package co.com.novapay.r2dbc.transaction;

import co.com.novapay.model.account.Account;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.transaction.TransactionStatus;
import co.com.novapay.model.user.UserId;
import co.com.novapay.r2dbc.account.AccountR2dbcAdapter;
import co.com.novapay.r2dbc.shared.R2dbcTransactionManagerAdapter;
import co.com.novapay.usecase.transaction.TransferUseCase;
import io.r2dbc.spi.ConnectionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.r2dbc.DataR2dbcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.r2dbc.connection.R2dbcTransactionManager;
import org.springframework.r2dbc.connection.init.ConnectionFactoryInitializer;
import org.springframework.r2dbc.connection.init.ResourceDatabasePopulator;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

@DataR2dbcTest
@Testcontainers
@TestPropertySource(properties = "spring.flyway.enabled=false")
@Import({AccountR2dbcAdapter.class, TransactionR2dbcAdapter.class, TransferFlowIT.TestConfig.class})
class TransferFlowIT {

	@Container
	@ServiceConnection
	static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine").withStartupTimeout(java.time.Duration.ofMinutes(3));

	@Autowired TransferUseCase transferUseCase;
	@Autowired AccountR2dbcAdapter accounts;
	@Autowired R2dbcTransactionManagerAdapter txManager;

	@Test
	void transferenciaAtomicaActualizaAmbasCuentasYRegistraLaTransaccion() {
		Account origen = Account.open("ACC-SRC", UserId.newId(), Money.of("100", "USD"));
		Account destino = Account.open("ACC-DST", UserId.newId(), Money.of("0", "USD"));
		accounts.save(origen).block();
		accounts.save(destino).block();

		StepVerifier.create(transferUseCase.transfer(origen.id(), destino.id(), Money.of("70", "USD")))
				.assertNext(tx -> assertThat(tx.status()).isEqualTo(TransactionStatus.COMPLETED))
				.verifyComplete();

		StepVerifier.create(accounts.findById(origen.id()))
				.assertNext(a -> assertThat(a.balance()).isEqualTo(Money.of("30.00", "USD")))
				.verifyComplete();
		StepVerifier.create(accounts.findById(destino.id()))
				.assertNext(a -> assertThat(a.balance()).isEqualTo(Money.of("70.00", "USD")))
				.verifyComplete();
	}

	@Test
	void siFallaDentroDeLaTransaccionSeRevierteTodo() {
		Account nueva = Account.open("ACC-RB", UserId.newId(), Money.of("50", "USD"));


		Mono<Account> operacionQueFalla = accounts.save(nueva)
				.then(Mono.<Account>error(new RuntimeException("fallo simulado")));

		StepVerifier.create(txManager.executeInTransaction(operacionQueFalla))
				.expectErrorMessage("fallo simulado")
				.verify();


		StepVerifier.create(accounts.findById(nueva.id()))
				.verifyComplete();
	}

	@TestConfiguration
	static class TestConfig {
		@Bean
		ConnectionFactoryInitializer schemaInitializer(ConnectionFactory connectionFactory) {
			ConnectionFactoryInitializer init = new ConnectionFactoryInitializer();
			init.setConnectionFactory(connectionFactory);
			init.setDatabasePopulator(new ResourceDatabasePopulator(new ClassPathResource("schema.sql")));
			return init;
		}


		@Bean
		R2dbcTransactionManagerAdapter transactionManagerAdapter(ConnectionFactory cf) {
			return new R2dbcTransactionManagerAdapter(new R2dbcTransactionManager(cf));
		}

		@Bean
		TransferUseCase transferUseCase(AccountR2dbcAdapter accounts,
										TransactionR2dbcAdapter transactions,
										R2dbcTransactionManagerAdapter txManager) {
			return new TransferUseCase(accounts, transactions, txManager);
		}
	}
}