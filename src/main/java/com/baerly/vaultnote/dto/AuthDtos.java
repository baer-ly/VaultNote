package com.baerly.vaultnote.dto;

public class AuthDtos {
	private AuthDtos() {

	}
	public record LoginRequest(String username, String password) {}
	public record RegisterRequest(String username, String password, String bio) {}
	public record UpdateBioRequest(String bio) {}
}
