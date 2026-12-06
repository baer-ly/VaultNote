package com.baerly.vaultnote.controller;

import com.baerly.vaultnote.dto.NoteDtos;
import com.baerly.vaultnote.repository.NoteRepository;
import com.baerly.vaultnote.service.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

	private final NoteRepository noteRepository;
	private final JwtService jwtService;

	public NoteController(NoteRepository noteRepository, JwtService jwtService) {
		this.noteRepository = noteRepository;
		this.jwtService = jwtService;
	}

	@PostMapping("")
	public ResponseEntity<Void> createNote(
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String auth,
			@RequestBody NoteDtos.NoteRequest req) {
		Claims claims = requireClaims(auth);
		noteRepository.createNote(
				claims.get("id", Integer.class),
				req.title(),
				req.content(),
				req.isPrivate()
		);
		return ResponseEntity.status(HttpStatus.CREATED).build();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Map<String, Object>> getNote(
			@PathVariable int id,
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String auth) {
		Claims claims = requireClaims(auth);
		// Inside getNote:
		Map<String, Object> note = requireNote(id);
		Object rawPrivate = note.get("ISPRIVATE");
		boolean isPrivate = rawPrivate instanceof Boolean b ? b : ((Number) rawPrivate).intValue() != 0;
		int ownerId = ((Number) note.get("OWNERID")).intValue();
		int requesterId = ((Number) claims.get("id")).intValue();
		String role = claims.get("role", String.class);


		if (isPrivate && ownerId != requesterId && !"ADMIN".equals(role)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN);
		}
		return ResponseEntity.ok(note);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Void> updateNote(
			@PathVariable int id,
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String auth,
			@RequestBody NoteDtos.NoteRequest req) {
		requireOwnedNote(id, auth);
		noteRepository.updateNote(id, req.title(), req.content(), req.isPrivate());
		return ResponseEntity.ok().build();
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteNote(
			@PathVariable int id,
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String auth) {
		requireOwnedNote(id, auth);
		noteRepository.deleteNote(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/search")
	public List<Map<String, Object>> searchNotes(
			@RequestParam(defaultValue = "") String q) {
		return noteRepository.searchPublicNotes(q);
	}

	// --- Private Helper Methods ---

	private Claims requireClaims(String auth) {
		Claims claims = jwtService.extractClaims(auth);
		if (claims == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
		}
		return claims;
	}

	private Map<String, Object> requireNote(int id) {
		List<Map<String, Object>> notes = noteRepository.findById(id);
		if (notes.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}
		return notes.get(0);
	}

	private void requireOwnedNote(int id, String auth) {
		Claims claims = requireClaims(auth);
		Map<String, Object> note = requireNote(id);
		int ownerId = ((Number) note.get("OWNERID")).intValue();
		if (ownerId != claims.get("id", Integer.class)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN);
		}
	}
}
