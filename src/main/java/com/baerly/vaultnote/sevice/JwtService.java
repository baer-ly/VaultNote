package com.baerly.vaultnote.sevice;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {
	private final SecretKey key;
	private static final long EXPIRATION_MS = 86400000L;
	public JwtService(@Value("${vaultnote.jwt.secret}") String secret) {
		byte[] byteKey = Decoders.BASE64.decode(secret);
		this.key = Keys.hmacShaKeyFor(byteKey);
	}

	public String generateToken(int userId, String username, String role) {
		Date now = new Date();
		Date exp = new Date(now.getTime() + EXPIRATION_MS);

		return Jwts.builder().subject(username).claim("Id",userId).claim("Role", role).issuedAt(now)
				.expiration(exp).signWith(this.key).compact();
	}

	public Claims extractClaims(String authHeader) {
		if (authHeader == null || !authHeader.startsWith("Bearer")){
			return null;
		}
		try {
			String token = authHeader.substring(7);
			return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
		} catch (JwtException e) {
			return null;
		}
	}
}
