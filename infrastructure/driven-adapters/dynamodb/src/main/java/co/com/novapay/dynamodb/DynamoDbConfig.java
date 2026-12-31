package co.com.novapay.dynamodb;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbAsyncClient;

import java.net.URI;

@Configuration
public class DynamoDbConfig {

	@Bean
	public DynamoDbAsyncClient dynamoDbAsyncClient(
			@Value("${novapay.dynamodb.endpoint}")
			String endpoint,

			@Value("${novapay.dynamodb.region:us-east-1}")
			String region) {
		return DynamoDbAsyncClient.builder()
				.endpointOverride(URI.create(endpoint))
				.region(Region.of(region))
				.credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("local", "local")))
				.build();
	}

	@Bean
	public DynamoDbEnhancedAsyncClient dynamoDbEnhancedAsyncClient(DynamoDbAsyncClient client){
		return DynamoDbEnhancedAsyncClient.builder().dynamoDbClient(client).build();
	}

	@Bean
	public DynamoDbAsyncTable<AuditItem> auditTable(
			DynamoDbEnhancedAsyncClient enhanced,
			@Value("${novapay.dynamodb.table:audit_log}") String tableName) {
		return enhanced.table(tableName, TableSchema.fromBean(AuditItem.class));
	}

	@Bean
	public ApplicationRunner auditTableInitializer(DynamoDbAsyncClient client,
												   DynamoDbAsyncTable<AuditItem> table) {
		return args -> {
			table.createTable().exceptionally(ex -> null).join();
			client.waiter().waitUntilTableExists(b -> b.tableName(table.tableName())).join();
		};
	}
}
