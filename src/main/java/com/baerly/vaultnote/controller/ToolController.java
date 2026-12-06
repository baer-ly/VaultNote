package com.baerly.vaultnote.controller;

import com.baerly.vaultnote.service.JwtService;
import com.baerly.vaultnote.service.ToolService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URISyntaxException;
import java.util.Map;

@RestController
@RequestMapping("/api/tools")
public class ToolController {

	private final ToolService toolService;
	private final JwtService jwtService;

	public ToolController(ToolService toolService, JwtService jwtService) {
		this.toolService = toolService;
		this.jwtService = jwtService;
	}

	@GetMapping("/preview")
	public ResponseEntity<Map<String, String>> previewLink(
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String auth,
			@RequestParam String url) {
		if (jwtService.extractClaims(auth) == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		try {
			String snippet = toolService.fetchLinkPreview(url);
			return ResponseEntity.ok(Map.of("url", url, "preview", snippet));
		} catch (IllegalArgumentException | URISyntaxException e) {
			return ResponseEntity.badRequest().build();
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
		}
	}

	@PostMapping("/import-xml")
	public ResponseEntity<Map<String, String>> importXml(
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String auth,
			@RequestBody String xmlContent) {
		if (jwtService.extractClaims(auth) == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		try {
			String text = toolService.parseXmlNote(xmlContent);
			return ResponseEntity.ok(Map.of("parsedText", text));
		} catch (Exception e) {
			return ResponseEntity.badRequest().build();
		}
	}
}
