package co.com.novapay.dynamodb;

import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.transaction.Transaction;
import co.com.novapay.model.transaction.TransactionStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.test.StepVerifier;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbAsyncClient;
import org.junit.jupiter.api.Disabled;
import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@Disabled("DynamoDB se verifica mediante docker compose y postman")
public class DynamoDbAuditAdapterIT {

	@Container
	static GenericContainer<?> dynamo =
			new GenericContainer<>("amazon/dynamodb-local:latest").withExposedPorts(8000);

	static DynamoDbAuditAdapter adapter;

	@BeforeAll
	static void setup() {
		String endpoint = "http://" + dynamo.getHost() + ":" + dynamo.getMappedPort(8000);
		DynamoDbAsyncClient client = DynamoDbAsyncClient.builder()
				.endpointOverride(URI.create(endpoint))
				.region(Region.US_EAST_1)
				.credentialsProvider(StaticCredentialsProvider.create(
						AwsBasicCredentials.create("local", "local")))
				.build();

		DynamoDbEnhancedAsyncClient enhanced = DynamoDbEnhancedAsyncClient.builder()
				.dynamoDbClient(client).build();
		DynamoDbAsyncTable<AuditItem> table = enhanced.table("audit_log", TableSchema.fromBean(AuditItem.class));

		table.createTable().join();
		client.waiter().waitUntilTableExists(b -> b.tableName("audit_log")).join();

		adapter = new DynamoDbAuditAdapter(table);
	}

	@Test
	void registraUnaTransferenciaYLaListaEnAmbasCuentas() {
		AccountId origen = AccountId.newId();
		AccountId destino = AccountId.newId();
		Transaction tx = Transaction.transfer(origen, destino, Money.of("70", "USD")).complete();

		StepVerifier.create(adapter.record(tx)).verifyComplete();


		StepVerifier.create(adapter.findByAccount(origen).collectList())
				.assertNext(list -> {
					assertThat(list).hasSize(1);
					assertThat(list.get(0).status()).isEqualTo(TransactionStatus.COMPLETED);
				})
				.verifyComplete();


		StepVerifier.create(adapter.findByAccount(destino))
				.expectNextCount(1)
				.verifyComplete();
	}

}
