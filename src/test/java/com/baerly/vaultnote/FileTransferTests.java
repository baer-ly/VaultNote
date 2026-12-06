package com.baerly.vaultnote;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FileTransferTests extends BaseIntegrationTest {

	@Test
	void uploadDownloadAndTraversalBlock() {
		HttpHeaders aliceHeaders = authHeadersFor("alice", "Alice123!");

		ByteArrayResource resource = new ByteArrayResource("hello attachment".getBytes(StandardCharsets.UTF_8)) {
			@Override
			public String getFilename() {
				return "report.txt";
			}
		};
		MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
		body.add("file", resource);

		// 1. Upload report.txt -> 201 Created
		Map uploadBody = client.post()
				.uri("/api/files/upload")
				.headers(h -> h.addAll(aliceHeaders))
				.contentType(MediaType.MULTIPART_FORM_DATA)
				.body(body)
				.exchange()
				.expectStatus().isCreated()
				.expectBody(Map.class)
				.returnResult()
				.getResponseBody();

		assertNotNull(uploadBody);
		assertEquals("report.txt", uploadBody.get("filename"));

		// 2. Download report.txt -> 200 OK + matching content
		byte[] downloaded = client.get()
				.uri("/api/files/download?name=report.txt")
				.headers(h -> h.addAll(aliceHeaders))
				.exchange()
				.expectStatus().isOk()
				.expectBody(byte[].class)
				.returnResult()
				.getResponseBody();

		assertNotNull(downloaded);
		assertEquals("hello attachment", new String(downloaded, StandardCharsets.UTF_8));

		// Points to Path traversal attempt -> 400 Bad Request
		client.get()
				.uri("/api/files/download?name=../pom.xml")
				.headers(h -> h.addAll(aliceHeaders))
				.exchange()
				.expectStatus().isBadRequest();
	}
}
