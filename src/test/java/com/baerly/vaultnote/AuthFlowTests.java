package com.baerly.vaultnote;

import com.baerly.vaultnote.dto.AuthDtos;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AuthFlowTests extends BaseIntegrationTest {

	@Test
	void testRegisterDuplicateAndLogin() {
		AuthDtos.RegisterRequest registerReq = new AuthDtos.RegisterRequest(
				"charlie", "charliePass123", "Charlie's bio");

		// 1. Register "charlie" -> 201 Created
		client.post()
				.uri("/api/auth/register")
				.body(registerReq)
				.exchange()
				.expectStatus().isCreated();

		// 2. Register "charlie" again -> 409 Conflict
		client.post()
				.uri("/api/auth/register")
				.body(registerReq)
				.exchange()
				.expectStatus().isEqualTo(409);

		// 3. Log in as "charlie" -> 200 OK + non-null token
		Map loginBody = client.post()
				.uri("/api/auth/login")
				.body(new AuthDtos.LoginRequest("charlie", "charliePass123"))
				.exchange()
				.expectStatus().isOk()
				.expectBody(Map.class)
				.returnResult()
				.getResponseBody();

		assertNotNull(loginBody);
		assertNotNull(loginBody.get("token"));
	}

	@Test
	void testInvalidPasswordRejected() {
		client.post()
				.uri("/api/auth/login")
				.body(new AuthDtos.LoginRequest("alice", "wrongpassword"))
				.exchange()
				.expectStatus().isUnauthorized();
	}
}
