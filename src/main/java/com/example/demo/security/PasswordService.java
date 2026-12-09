package com.example.demo.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Hash de contrasenas, PIN y OTP con bcrypt (costo 12).
 * Se aplica un pre-hash SHA-256 (Base64) antes de bcrypt para evitar el limite de 72 bytes.
 */
@Service
public class PasswordService {

	private final PasswordEncoder encoder = new BCryptPasswordEncoder(12);

	private String prehash(String texto) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] digest = md.digest(texto.getBytes(StandardCharsets.UTF_8));
			return Base64.getEncoder().encodeToString(digest);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 no disponible", e);
		}
	}

	public String encode(String texto) {
		return encoder.encode(prehash(texto));
	}

	public boolean matches(String texto, String hash) {
		if (texto == null || hash == null) {
			return false;
		}
		return encoder.matches(prehash(texto), hash);
	}
}
