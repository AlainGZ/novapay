package co.com.novapay.model.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;


public record Money(BigDecimal amount, Currency currency) {

		public Money {
		Objects.requireNonNull(amount, DomainMessages.NULL_AMOUNT);
		Objects.requireNonNull(currency, DomainMessages.NULL_CURRENCY);

		if (amount.signum() < 0) {
			throw new InvalidMoneyException(DomainMessages.NEGATIVE_AMOUNT.formatted(amount));
		}

		try {

			amount = amount.setScale(currency.getDefaultFractionDigits(), RoundingMode.UNNECESSARY);
		} catch (ArithmeticException e) {
			throw new InvalidMoneyException(DomainMessages.SCALE_EXCEEDED.formatted(
					amount, currency.getDefaultFractionDigits(), currency.getCurrencyCode()));
		}
	}


	public static Money of(BigDecimal amount, Currency currency) {
		return new Money(amount, currency);
	}


	public static Money of(String amount, String currencyCode) {
		return new Money(new BigDecimal(amount), Currency.getInstance(currencyCode));
	}


	public static Money zero(Currency currency) {
		return new Money(BigDecimal.ZERO, currency);
	}


	public Money add(Money other) {
		requireSameCurrency(other);
		return new Money(this.amount.add(other.amount), this.currency);
	}


	public Money subtract(Money other) {
		requireSameCurrency(other);
		BigDecimal result = this.amount.subtract(other.amount);
		if (result.signum() < 0) {
			throw new InsufficientFundsException(DomainMessages.INSUFFICIENT_FUNDS.formatted(this.amount, other.amount));
		}
		return new Money(result, this.currency);
	}


	public boolean isGreaterThanOrEqual(Money other) {
		requireSameCurrency(other);
		return this.amount.compareTo(other.amount) >= 0;
	}

	public boolean isPositive() {
		return this.amount.signum() > 0;
	}

	public boolean isZero() {
		return this.amount.signum() == 0;
	}


	private void requireSameCurrency(Money other) {
		Objects.requireNonNull(other, DomainMessages.NULL_OTHER_AMOUNT);
		if (!this.currency.equals(other.currency)) {
			throw new CurrencyMismatchException(DomainMessages.CURRENCY_MISMATCH.formatted(this.currency.getCurrencyCode(), other.currency.getCurrencyCode()));
		}
	}
}