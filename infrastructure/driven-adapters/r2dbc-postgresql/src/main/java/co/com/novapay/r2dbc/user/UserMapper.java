package co.com.novapay.r2dbc.user;

import co.com.novapay.model.user.Email;
import co.com.novapay.model.user.Role;
import co.com.novapay.model.user.User;
import co.com.novapay.model.user.UserId;

public final class UserMapper {

	private UserMapper() {}

	public static User toDomain(UserData d) {
		return User.rehydrate(new UserId(d.id()), Email.of(d.email()), d.passwordHash(), Role.valueOf(d.role()));
	}

	public static UserData toData(User u) {
		return new UserData(u.id().value(), u.email().value(), u.passwordHash(), u.role().name());
	}
}