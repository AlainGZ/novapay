package co.com.novapay.model.user.gateways;

import co.com.novapay.model.user.User;

public interface TokenProvider {
	String generate(User user);
}
