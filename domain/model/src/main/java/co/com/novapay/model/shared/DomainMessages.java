package co.com.novapay.model.shared;

public final class DomainMessages {

	private DomainMessages(){}

	// --- Money ---
	public static final String NULL_AMOUNT       = "El monto no puede ser nulo";
	public static final String NULL_CURRENCY     = "La moneda no puede ser nula";
	public static final String NULL_OTHER_AMOUNT = "El otro monto no puede ser nulo";
	public static final String NEGATIVE_AMOUNT   = "El monto no puede ser negativo: %s";
	public static final String SCALE_EXCEEDED    = "El monto %s excede los %d decimales permitidos para %s";
	public static final String CURRENCY_MISMATCH = "Monedas incompatibles: %s vs %s";
	public static final String INSUFFICIENT_FUNDS = "Saldo insuficiente: %s - %s";

	// --- Identificadores ---
	public static final String NULL_ACCOUNT_ID     = "El id de cuenta no puede ser nulo";
	public static final String NULL_USER_ID        = "El id de usuario no puede ser nulo";
	public static final String NULL_TRANSACTION_ID = "El id de transacción no puede ser nulo";
}
