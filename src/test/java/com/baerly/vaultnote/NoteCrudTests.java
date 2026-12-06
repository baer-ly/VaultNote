package com.baerly.vaultnote;

import com.baerly.vaultnote.dto.NoteDtos;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NoteCrudTests extends BaseIntegrationTest {

	@Test
	void noteAccessControlAndSearch() {
		HttpHeaders aliceHeaders = authHeadersFor("alice", "Alice123!");

		// 1. Alice can read her own private note (ID 2) -> 200 OK
		client.get()
				.uri("/api/notes/2")
				.headers(h -> h.addAll(aliceHeaders))
				.exchange()
				.expectStatus().isOk();

		// 2. Alice is blocked from reading Admin's private note (ID 1) -> 403 Forbidden
		client.get()
				.uri("/api/notes/1")
				.headers(h -> h.addAll(aliceHeaders))
				.exchange()
				.expectStatus().isForbidden();

		// 3. Alice creates a new public note -> 201 Created
		client.post().uri("/api/notes").headers(h -> h.addAll(aliceHeaders)).body(new NoteDtos.NoteRequest("Public Guide", "Shared info", false))
				.exchange()
				.expectStatus().isCreated();

		// 4. Public search finds Alice's new public note -> 200 OK
		List results = client.get().uri("/api/notes/search?q=Guide").exchange().expectStatus().isOk().expectBody(List.class)
				.returnResult()
				.getResponseBody();

		assertNotNull(results);
		assertEquals(1, results.size());
	}
}
