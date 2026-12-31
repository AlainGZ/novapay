package co.com.novapay.dynamodb;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

@DynamoDbBean
public class AuditItem {

	private String accountId;
	private String sortKey;
	private String transactionId;
	private String sourceAccountId;
	private String destinationAccountId;
	private String type;
	private String amount;
	private String currency;
	private String status;
	private String createdAt;

	@DynamoDbPartitionKey
	public String getAccountId() { return accountId; }
	public void setAccountId(String accountId) { this.accountId = accountId; }

	@DynamoDbSortKey
	public String getSortKey() { return sortKey; }
	public void setSortKey(String sortKey) { this.sortKey = sortKey; }

	public String getTransactionId() { return transactionId; }
	public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

	public String getSourceAccountId() { return sourceAccountId; }
	public void setSourceAccountId(String sourceAccountId) { this.sourceAccountId = sourceAccountId; }

	public String getDestinationAccountId() { return destinationAccountId; }
	public void setDestinationAccountId(String destinationAccountId) { this.destinationAccountId = destinationAccountId; }

	public String getType() { return type; }
	public void setType(String type) { this.type = type; }

	public String getAmount() { return amount; }
	public void setAmount(String amount) { this.amount = amount; }

	public String getCurrency() { return currency; }
	public void setCurrency(String currency) { this.currency = currency; }

	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }

	public String getCreatedAt() { return createdAt; }
	public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

}
