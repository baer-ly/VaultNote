package com.baerly.vaultnote.controller;


import com.baerly.vaultnote.dto.AuthDtos;
import com.baerly.vaultnote.repository.UserRepository;
import com.baerly.vaultnote.service.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final UserRepository userRepository;
	private final JwtService jwtService;

	public AuthController(UserRepository userRepository, JwtService jwtService) {
		this.userRepository = userRepository;
		this.jwtService = jwtService;

	}

	@PostMapping("/register")
	public ResponseEntity<Void> register(@RequestBody AuthDtos.RegisterRequest request) {
		if (request.username() == null || request.username().isBlank() || request.password() == null || request.password().isBlank()) {
			return ResponseEntity.badRequest().build();
		}

		if (userRepository.existsByName(request.username())) {
			return ResponseEntity.status(HttpStatus.CONFLICT).build();
		}
		userRepository.createUser(request.username(), request.password(), request.bio());
		return ResponseEntity.status(HttpStatus.CREATED).build();
	}

	@PostMapping("/login")
	public ResponseEntity<Map<String,String>> login(@RequestBody AuthDtos.LoginRequest req) {
		List<Map<String, Object>> users = userRepository.findByUsernameAndPassword(req.username(), req.password());
		if (users.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		Map<String, Object> user = users.get(0);
		int id = ((Number)user.get("ID")).intValue();
		String username = user.get("USERNAME").toString();
		String role = user.get("ROLE").toString();

		String token = jwtService.generateToken(id, username, role);
		return ResponseEntity.ok(Map.of("token", token));
	}
}
