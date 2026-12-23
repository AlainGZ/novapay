package co.com.novapay.api.auth;

import co.com.novapay.model.user.User;

public final class AuthDtos {

	private AuthDtos(){}

	public record RegisterRequest(String email, String password){}

	public record LoginRequest(String email, String password){}

	public record TokenResponse(String token, String type){}

	public record UserResponse(String id, String email, String role){
		public static UserResponse from(User u){
			return new UserResponse(u.id().value().toString(), u.email().value(), u.role().name());
		}
	}
}
