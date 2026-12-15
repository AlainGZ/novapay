package co.com.novapay.model.user;

import co.com.novapay.model.shared.DomainMessages;

import java.util.Objects;

public class User {

	private final UserId id;
	private final Email email;
	private final String passwordHash;
	private final Role role;

	private User(UserId id, Email email, String passwordHash, Role role){
		this.id = Objects.requireNonNull(id, DomainMessages.NULL_USER_ID);
		this.email = Objects.requireNonNull(email, DomainMessages.NULL_EMAIL);
		this.role = Objects.requireNonNull(role, DomainMessages.NULL_ROLE);
		Objects.requireNonNull(passwordHash, DomainMessages.NULL_PASSWORD_HASH);
		if (passwordHash.isBlank()){
			throw new IllegalArgumentException(DomainMessages.BLANK_PASSWORD_HASH);
		}
		this.passwordHash = passwordHash;
	}

	public static User register(Email email, String passwordHash){
		return new User(UserId.newId(), email, passwordHash, Role.CLIENTE);
	}

	public static User rehydrate(UserId id, Email email, String passwordHash, Role role){
		return new User(id, email, passwordHash, role);
	}

	public UserId id() { return id;}
	public Email email() { return email;}
	public String passwordHash() { return passwordHash;}
	public Role role() {return role;}
}
