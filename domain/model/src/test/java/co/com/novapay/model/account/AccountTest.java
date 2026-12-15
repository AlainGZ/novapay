package co.com.novapay.model.account;

import co.com.novapay.model.shared.InsufficientFundsException;
import co.com.novapay.model.shared.Money;
import co.com.novapay.model.user.UserId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountTest {

	private static Account cuentaCon(String saldo) {
		return Account.open("ACC-001", UserId.newId(), Money.of(saldo, "USD"));
	}

	@Test
	void seAbreConSaldoInicialYVersionCero() {
		Account a = cuentaCon("0");
		assertThat(a.balance()).isEqualTo(Money.of("0", "USD"));
		assertThat(a.version()).isZero();
	}

	@Test
	void depositarAumentaSaldoYSubeVersion() {
		Account a = cuentaCon("100").deposit(Money.of("50", "USD"));
		assertThat(a.balance()).isEqualTo(Money.of("150.00", "USD"));
		assertThat(a.version()).isEqualTo(1);
	}

	@Test
	void retirarDisminuyeSaldoYSubeVersion() {
		Account a = cuentaCon("100").withdraw(Money.of("30", "USD"));
		assertThat(a.balance()).isEqualTo(Money.of("70.00", "USD"));
		assertThat(a.version()).isEqualTo(1);
	}

	@Test
	void retirarMasDelSaldoLanzaSaldoInsuficiente() {
		assertThatThrownBy(() -> cuentaCon("30").withdraw(Money.of("50", "USD")))
				.isInstanceOf(InsufficientFundsException.class);
	}

	@Test
	void depositarMontoNoPositivoFalla() {
		assertThatThrownBy(() -> cuentaCon("100").deposit(Money.of("0", "USD")))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void operacionesEncadenadasAcumulanVersion() {
		Account a = cuentaCon("100")
				.deposit(Money.of("50", "USD"))   // v1
				.withdraw(Money.of("20", "USD"));  // v2
		assertThat(a.balance()).isEqualTo(Money.of("130.00", "USD"));
		assertThat(a.version()).isEqualTo(2);
	}
}
