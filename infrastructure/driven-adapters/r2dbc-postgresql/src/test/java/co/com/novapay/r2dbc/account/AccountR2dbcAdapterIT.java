package co.com.novapay.r2dbc.account;

import co.com.novapay.model.account.Account;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.shared.OptimisticLockConflictException;
import co.com.novapay.model.user.UserId;
import io.r2dbc.spi.ConnectionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.data.r2dbc.DataR2dbcTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.r2dbc.connection.init.ConnectionFactoryInitializer;
import org.springframework.r2dbc.connection.init.ResourceDatabasePopulator;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.test.StepVerifier;

import org.springframework.beans.factory.annotation.Autowired;

@DataR2dbcTest
@Testcontainers
@TestPropertySource(properties = "spring.flyway.enabled=false")
@Import({AccountR2dbcAdapter.class, AccountR2dbcAdapterIT.TestConfig.class})
public class AccountR2dbcAdapterIT {

	@Container
	@ServiceConnection
	static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine").withStartupTimeout(java.time.Duration.ofMinutes(3));

	@Autowired
	AccountR2dbcAdapter adapter;

	@Test
	void insertaUnaCuentaNuevaYLaRecuperaPorId(){
		Account nueva = Account.open("ACC-INS", UserId.newId(), Money.of("100", "USD"));

		StepVerifier.create(adapter.save(nueva))
				.expectNextCount(1)
				.verifyComplete();

		StepVerifier.create(adapter.findById(nueva.id()))
				.assertNext(a -> {
					org.assertj.core.api.Assertions.assertThat(a.balance()).isEqualTo(Money.of("100.00", "USD"));
					org.assertj.core.api.Assertions.assertThat(a.version()).isZero();
				})
				.verifyComplete();
	}

	@Test
	void detectaConflictoDeConcurrenciaPorVersion() {
		Account nueva = Account.open("ACC-OPT", UserId.newId(), Money.of("100", "USD"));
		adapter.save(nueva).block();

		Account base = adapter.findById(nueva.id()).block();
		Account a1 = base.deposit(Money.of("10", "USD"));
		Account a2 = base.deposit(Money.of("20", "USD"));


		StepVerifier.create(adapter.save(a1)).expectNextCount(1).verifyComplete();


		StepVerifier.create(adapter.save(a2))
				.expectError(OptimisticLockConflictException.class)
				.verify();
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
	}
}
