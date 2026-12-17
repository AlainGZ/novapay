package co.com.novapay.usecase.transaction;

import co.com.novapay.model.account.Account;
import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.account.gateways.AccountRepository;
import co.com.novapay.model.shared.DomainMessages;
import co.com.novapay.model.shared.EntityNotFoundException;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.transaction.Transaction;
import co.com.novapay.model.transaction.gateways.TransactionRepository;
import reactor.core.publisher.Mono;

public class TransferUseCase {

	private final AccountRepository accountRepository;
	private final TransactionRepository transactionRepository;

	public TransferUseCase(AccountRepository accountRepository, TransactionRepository transactionRepository){
		this.accountRepository = accountRepository;
		this.transactionRepository = transactionRepository;
	}

	public Mono<Transaction> transfer(AccountId sourceId, AccountId destinationId, Money amount){

		Transaction pending = Transaction.transfer(sourceId, destinationId, amount);

		return loadAccount(sourceId)
				.zipWith(loadAccount(destinationId))
				.flatMap(pair -> {
					Account source = pair.getT1();
					Account destination = pair.getT2();

					Account debited = source.withdraw(amount);
					Account credited = destination.deposit(amount);

					return Mono.when(
							accountRepository.save(debited),
							accountRepository.save(credited))
					.then(transactionRepository.save(pending.complete()));
				});

	}

	private Mono<Account> loadAccount(AccountId id){
		return accountRepository.findById(id)
				.switchIfEmpty(Mono.defer(() -> Mono.error(new EntityNotFoundException(DomainMessages.ACCOUNT_NOT_FOUND.formatted(id.value())))));
	}
}
