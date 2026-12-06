package com.baerly.vaultnote;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ToolTests extends BaseIntegrationTest {

	@Test
	void xmlImportAndSsrfLocalhostBlock() {
		HttpHeaders aliceHeaders = authHeadersFor("alice", "Alice123!");

		// 1. Clean XML import -> 200 OK
		Map xmlBody = client.post()
				.uri("/api/tools/import-xml")
				.headers(h -> h.addAll(aliceHeaders))
				.contentType(MediaType.APPLICATION_XML)
				.body("<note>Clean Content</note>")
				.exchange()
				.expectStatus().isOk()
				.expectBody(Map.class)
				.returnResult()
				.getResponseBody();

		assertNotNull(xmlBody);
		assertEquals("Clean Content", xmlBody.get("parsedText"));

		// 2. DOCTYPE / XXE payload -> 400 Bad Request
		String xxePayload = "<?xml version=\"1.0\"?><!DOCTYPE note [<!ENTITY xxe SYSTEM \"file:///etc/hosts\">]><note>&xxe;</note>";
		client.post()
				.uri("/api/tools/import-xml")
				.headers(h -> h.addAll(aliceHeaders))
				.contentType(MediaType.APPLICATION_XML)
				.body(xxePayload)
				.exchange()
				.expectStatus().isBadRequest();

		// 3. Localhost SSRF attempt -> 400 Bad Request
		client.get()
				.uri("/api/tools/preview?url=http://127.0.0")
				.headers(h -> h.addAll(aliceHeaders))
				.exchange()
				.expectStatus().isBadRequest();
	}
}
