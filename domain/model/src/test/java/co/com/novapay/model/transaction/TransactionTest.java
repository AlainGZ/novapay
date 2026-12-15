package co.com.novapay.model.transaction;

import co.com.novapay.model.account.AccountId;
import co.com.novapay.model.shared.InvalidTransactionStateException;
import co.com.novapay.model.shared.Money;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionTest {

	private static final Money USD_10 = Money.of("10", "USD");

	@Test
	void laTransferenciaNaceEnEstadoPending() {
		Transaction t = Transaction.transfer(AccountId.newId(), AccountId.newId(), USD_10);
		assertThat(t.status()).isEqualTo(TransactionStatus.PENDING);
		assertThat(t.type()).isEqualTo(TransactionType.TRANSFER);
	}

	@Test
	void noSePuedeTransferirALaMismaCuenta() {
		AccountId misma = AccountId.newId();
		assertThatThrownBy(() -> Transaction.transfer(misma, misma, USD_10))
				.isInstanceOf(InvalidTransactionStateException.class);
	}

	@Test
	void pendingPuedeCompletarse() {
		Transaction t = Transaction.transfer(AccountId.newId(), AccountId.newId(), USD_10).complete();
		assertThat(t.status()).isEqualTo(TransactionStatus.COMPLETED);
	}

	@Test
	void unaTransaccionCompletadaNoPuedeRechazarse() {
		Transaction completada =
				Transaction.transfer(AccountId.newId(), AccountId.newId(), USD_10).complete();
		assertThatThrownBy(completada::reject)
				.isInstanceOf(InvalidTransactionStateException.class);
	}

	@Test
	void depositNoTieneCuentaOrigen() {
		Transaction t = Transaction.deposit(AccountId.newId(), USD_10);
		assertThat(t.source()).isNull();
		assertThat(t.destination()).isNotNull();
	}

}
