package com.baerly.vaultnote.controller;


import com.baerly.vaultnote.dto.AuthDtos;
import com.baerly.vaultnote.repository.UserRepository;
import com.baerly.vaultnote.service.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

	private final UserRepository userRepository;
	private final JwtService jwtService;

	public UserController(UserRepository userRepository, JwtService jwtService) {
		this.userRepository = userRepository;
		this.jwtService = jwtService;
	}

	@GetMapping("/{id}")
	public ResponseEntity<Map<String, Object>> getUser(
			@PathVariable int id,
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String auth) {

		Claims claims = jwtService.extractClaims(auth);
		if (claims == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		int requesterId = claims.get("id", Integer.class);
		String requesterRole = claims.get("role", String.class);
		boolean isOwner = requesterId == id;
		boolean isAdmin = "ADMIN".equals(requesterRole);

		if (!isOwner && !isAdmin) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		}

		List<Map<String, Object>> users = userRepository.findById(id);
		if (users.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		Map<String, Object> user = new java.util.HashMap<>(users.get(0));
		if (!isOwner) {
			user.remove("ROLE");
		}
		return ResponseEntity.ok(user);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Void> updateBio(
			@PathVariable int id,
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String auth,
			@RequestBody AuthDtos.UpdateBioRequest req) {
		Claims claims = jwtService.extractClaims(auth);
		if (claims == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		Integer tokenUserId = claims.get("id", Integer.class);
		if (tokenUserId == null || tokenUserId != id) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		}
		userRepository.updateBio(id, req.bio());
		return ResponseEntity.ok().build();
	}
}
