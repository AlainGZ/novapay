package co.com.novapay.usecase.transaction;

import co.com.novapay.model.account.Account;
import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.account.gateways.AccountRepository;
import co.com.novapay.model.shared.DomainMessages;
import co.com.novapay.model.shared.EntityNotFoundException;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.shared.TransactionManager;
import co.com.novapay.model.transaction.Transaction;
import co.com.novapay.model.transaction.gateways.TransactionRepository;
import reactor.core.publisher.Mono;

public class TransferUseCase {

	private final AccountRepository accountRepository;
	private final TransactionRepository transactionRepository;
	private final TransactionManager transactionManager;

	public TransferUseCase(AccountRepository accountRepository,
						   TransactionRepository transactionRepository,
						   TransactionManager transactionManager) {
		this.accountRepository = accountRepository;
		this.transactionRepository = transactionRepository;
		this.transactionManager = transactionManager;
	}

	public Mono<Transaction> transfer(AccountId sourceId, AccountId destinationId, Money amount) {
		Transaction pending = Transaction.transfer(sourceId, destinationId, amount);

		Mono<Transaction> operation = loadAccount(sourceId)
				.zipWith(loadAccount(destinationId))
				.flatMap(pair -> {
					Account debited = pair.getT1().withdraw(amount);
					Account credited = pair.getT2().deposit(amount);


					return accountRepository.save(debited)
							.then(accountRepository.save(credited))
							.then(transactionRepository.save(pending.complete()));
				});

		return transactionManager.executeInTransaction(operation);
	}

	private Mono<Account> loadAccount(AccountId id) {
		return accountRepository.findById(id)
				.switchIfEmpty(Mono.defer(() -> Mono.error(
						new EntityNotFoundException(DomainMessages.ACCOUNT_NOT_FOUND.formatted(id.value())))));
	}
}