package co.com.novapay.model.user.gateways;

public interface PasswordHasher {

	String hash(String rawPassword);
	boolean matches(String rawPassword, String hash);

}
