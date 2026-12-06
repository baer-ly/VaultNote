package com.baerly.vaultnote;

import com.baerly.vaultnote.config.DataSeeder;
import com.baerly.vaultnote.dto.AuthDtos;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.Map;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
public abstract class BaseIntegrationTest {

	@Autowired
	protected RestTestClient client;

	@Autowired
	protected DataSeeder dataSeeder;

	@BeforeEach
	void resetState() throws Exception {
		dataSeeder.resetAndSeed();
	}

	protected HttpHeaders authHeadersFor(String username, String password) {
		Map body = client.post()
				.uri("/api/auth/login")
				.body(new AuthDtos.LoginRequest(username, password))
				.exchange()
				.expectStatus().isOk()
				.expectBody(Map.class)
				.returnResult()
				.getResponseBody();

		String token = (String) body.get("token");
		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth(token);
		return headers;
	}
}
