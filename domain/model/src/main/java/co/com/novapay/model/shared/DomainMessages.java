package co.com.novapay.model.shared;

public final class DomainMessages {

	private DomainMessages(){}

	// Money
	public static final String NULL_AMOUNT       = "El monto no puede ser nulo";
	public static final String NULL_CURRENCY     = "La moneda no puede ser nula";
	public static final String NULL_OTHER_AMOUNT = "El otro monto no puede ser nulo";
	public static final String NEGATIVE_AMOUNT   = "El monto no puede ser negativo: %s";
	public static final String SCALE_EXCEEDED    = "El monto %s excede los %d decimales permitidos para %s";
	public static final String CURRENCY_MISMATCH = "Monedas incompatibles: %s vs %s";
	public static final String INSUFFICIENT_FUNDS = "Saldo insuficiente: %s - %s";

	// Identificadores
	public static final String NULL_ACCOUNT_ID     = "El id de cuenta no puede ser nulo";
	public static final String NULL_USER_ID        = "El id de usuario no puede ser nulo";
	public static final String NULL_TRANSACTION_ID = "El id de transacción no puede ser nulo";

	// User
	public static final String NULL_EMAIL            = "El correo no puede ser nulo";
	public static final String INVALID_EMAIL         = "Correo inválido: %s";
	public static final String NULL_PASSWORD_HASH    = "El hash de contraseña no puede ser nulo";
	public static final String BLANK_PASSWORD_HASH   = "El hash de contraseña no puede estar vacío";
	public static final String NULL_ROLE             = "El rol no puede ser nulo";

	// Account
	public static final String NULL_ACCOUNT_NUMBER   = "El número de cuenta no puede ser nulo";
	public static final String NULL_OWNER            = "El dueño de la cuenta no puede ser nulo";
	public static final String NULL_BALANCE          = "El saldo no puede ser nulo";
	public static final String DEPOSIT_NOT_POSITIVE  = "El monto a depositar debe ser positivo";
	public static final String WITHDRAW_NOT_POSITIVE = "El monto a retirar debe ser positivo";

	// Transaction
	public static final String NULL_TX_TYPE          = "El tipo de transacción no puede ser nulo";
	public static final String NULL_TX_STATUS        = "El estado de transacción no puede ser nulo";
	public static final String NULL_TX_AMOUNT        = "El monto de la transacción no puede ser nulo";
	public static final String INVALID_STATUS_CHANGE = "Transición de estado inválida: %s -> %s";
	public static final String SELF_TRANSFER         = "La cuenta origen y destino no pueden ser la misma";

	// Casos de uso
	public static final String ACCOUNT_NOT_FOUND = "Cuenta no encontrada: %s";
	public static final String USER_NOT_FOUND    = "Usuario no encontrado: %s";
	public static final String EMAIL_ALREADY_USED = "El correo ya está registrado: %s";

	// Persistencia
	public static final String CONCURRENCY_CONFLICT = "Conflicto de concurrencia al actualizar la cuenta: %s";

	// Autenticación
	public static final String INVALID_CREDENTIALS = "Credenciales inválidas";
}
