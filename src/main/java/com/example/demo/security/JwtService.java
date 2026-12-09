package com.example.demo.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.demo.exception.ApiException;
import com.example.demo.model.Usuario;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private final SecretKey key;
	private final long minutos;

	public JwtService(@Value("${jwt.secret}") String secret,
			@Value("${jwt.expiracion-minutos:120}") long minutos) {
		if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
			throw new IllegalStateException("JWT_SECRET debe tener al menos 32 caracteres");
		}
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.minutos = Math.min(minutos, 120);
	}

	public String generar(Usuario usuario, String perfil) {
		Instant ahora = Instant.now();
		return Jwts.builder()
				.subject(String.valueOf(usuario.getId()))
				.claim("email", usuario.getEmail())
				.claim("rol", usuario.getRol())
				.claim("perfil", perfil)
				.issuedAt(Date.from(ahora))
				.expiration(Date.from(ahora.plus(minutos, ChronoUnit.MINUTES)))
				.signWith(key, Jwts.SIG.HS256)
				.compact();
	}

	public Sesion validar(String token) {
		try {
			Claims c = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
			return new Sesion(Integer.valueOf(c.getSubject()), c.get("email", String.class),
					c.get("rol", String.class), c.get("perfil", String.class));
		} catch (JwtException | IllegalArgumentException e) {
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Token invalido o expirado");
		}
	}

	public int getMinutos() {
		return (int) minutos;
	}
}
