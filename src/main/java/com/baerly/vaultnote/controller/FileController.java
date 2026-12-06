package com.baerly.vaultnote.controller;

import com.baerly.vaultnote.service.FileStorageService;
import com.baerly.vaultnote.service.JwtService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
public class FileController {

	private final FileStorageService fileStorageService;
	private final JwtService jwtService;

	public FileController(FileStorageService fileStorageService, JwtService jwtService) {
		this.fileStorageService = fileStorageService;
		this.jwtService = jwtService;
	}

	@PostMapping("/upload")
	public ResponseEntity<Map<String, String>> uploadFile(
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String auth,
			@RequestParam("file") MultipartFile file) throws IOException {
		if (jwtService.extractClaims(auth) == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		if (file.isEmpty()) {
			return ResponseEntity.badRequest().build();
		}
		try {
			String savedName = fileStorageService.saveFile(file.getOriginalFilename(), file.getBytes());
			return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("filename", savedName));
		} catch (SecurityException | IllegalArgumentException e) {
			return ResponseEntity.badRequest().build();
		}
	}

	@GetMapping("/download")
	public ResponseEntity<byte[]> downloadFile(
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String auth,
			@RequestParam String name) throws IOException {
		if (jwtService.extractClaims(auth) == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		try {
			byte[] data = fileStorageService.loadFile(name);
			if (data == null) {
				return ResponseEntity.notFound().build();
			}
			return ResponseEntity.ok()
					.contentType(MediaType.APPLICATION_OCTET_STREAM)
					.body(data);
		} catch (SecurityException | IllegalArgumentException e) {
			return ResponseEntity.badRequest().build();
		}
	}
}
