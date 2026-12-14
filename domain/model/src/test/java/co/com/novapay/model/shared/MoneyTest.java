package co.com.novapay.model.shared;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

	private static final Currency USD = Currency.getInstance("USD");


	private static Money usd(String amount) {
		return Money.of(amount, "USD");
	}

	@Test
	void normalizaLaEscalaAlNumeroDeDecimalesDeLaMoneda() {
		Money m = usd("100");
		assertThat(m.amount()).isEqualByComparingTo("100.00");
		assertThat(m.amount().scale()).isEqualTo(2);
	}

	@Test
	void montosIgualesConDistintaEscalaDeEntradaSonIguales() {
		assertThat(usd("100")).isEqualTo(usd("100.00"));
		assertThat(usd("100")).hasSameHashCodeAs(usd("100.00"));
	}

	@Test
	void rechazaMontosNegativos() {
		assertThatThrownBy(() -> usd("-1"))
				.isInstanceOf(InvalidMoneyException.class);
	}

	@Test
	void rechazaMasDecimalesDeLosPermitidos() {
		assertThatThrownBy(() -> usd("10.555"))
				.isInstanceOf(InvalidMoneyException.class);
	}

	@Test
	void rechazaMontoNulo() {
		assertThatThrownBy(() -> Money.of((BigDecimal) null, USD))
				.isInstanceOf(NullPointerException.class);
	}

	@Test
	void sumaMontosDeLaMismaMoneda() {
		assertThat(usd("100.50").add(usd("9.50"))).isEqualTo(usd("110.00"));
	}

	@Test
	void sumarMonedasDistintasLanzaError() {
		Money euros = Money.of("10", "EUR");
		assertThatThrownBy(() -> usd("10").add(euros))
				.isInstanceOf(CurrencyMismatchException.class);
	}

	@Test
	void restaMontosDeLaMismaMoneda() {
		assertThat(usd("100").subtract(usd("30"))).isEqualTo(usd("70.00"));
	}

	@Test
	void restarMasDelSaldoLanzaSaldoInsuficiente() {
		assertThatThrownBy(() -> usd("30").subtract(usd("50")))
				.isInstanceOf(InsufficientFundsException.class);
	}

	@Test
	void comparaMontosConIsGreaterThanOrEqual() {
		assertThat(usd("100").isGreaterThanOrEqual(usd("100"))).isTrue();
		assertThat(usd("100").isGreaterThanOrEqual(usd("101"))).isFalse();
	}

	@Test
	void zeroCreaMontoCero() {
		assertThat(Money.zero(USD).isZero()).isTrue();
		assertThat(Money.zero(USD).isPositive()).isFalse();
	}
}