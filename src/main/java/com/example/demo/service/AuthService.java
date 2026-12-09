package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.TokenResponse;
import com.example.demo.dto.UsuarioResumen;
import com.example.demo.dto.VerifyOtpRequest;
import com.example.demo.exception.ApiException;
import com.example.demo.model.OtpChallenge;
import com.example.demo.model.Usuario;
import com.example.demo.repository.OtpChallengeRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.security.JwtService;
import com.example.demo.security.PasswordService;

@Service
public class AuthService {

	private final UsuarioRepository usuarioRepository;
	private final OtpChallengeRepository otpRepository;
	private final PasswordService passwordService;
	private final JwtService jwtService;
	private final OtpService otpService;
	private final int minutosOtp;
	private final int maxIntentos;

	public AuthService(UsuarioRepository usuarioRepository, OtpChallengeRepository otpRepository,
			PasswordService passwordService, JwtService jwtService, OtpService otpService,
			@Value("${otp.expira-minutos:5}") int minutosOtp, @Value("${otp.max-intentos:5}") int maxIntentos) {
		this.usuarioRepository = usuarioRepository;
		this.otpRepository = otpRepository;
		this.passwordService = passwordService;
		this.jwtService = jwtService;
		this.otpService = otpService;
		this.minutosOtp = minutosOtp;
		this.maxIntentos = maxIntentos;
	}

	public static UsuarioResumen resumen(Usuario u) {
		return new UsuarioResumen(u.getId(), u.getNombres(), u.getApellidos(), u.getEmail(), u.getRol(), u.getNivel(), u.getXp());
	}

	private static boolean vacio(String s) {
		return s == null || s.isBlank();
	}

	public UsuarioResumen registrar(RegisterRequest r) {
		if (r == null || vacio(r.nombres()) || vacio(r.apellidos()) || vacio(r.email()) || vacio(r.contrasena())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "nombres, apellidos, email y contrasena son obligatorios");
		}
		String email = r.email().trim().toLowerCase();
		if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "El correo no es valido");
		}
		if (r.contrasena().length() < 8) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "La contrasena debe tener al menos 8 caracteres");
		}
		if (usuarioRepository.existsByEmail(email)) {
			throw new ApiException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo");
		}
		Usuario u = new Usuario();
		u.setNombres(r.nombres().trim());
		u.setApellidos(r.apellidos().trim());
		u.setEmail(email);
		u.setContrasena(passwordService.encode(r.contrasena()));
		u.setRol("cliente");
		return resumen(usuarioRepository.save(u));
	}

	public LoginResponse login(LoginRequest r) {
		if (r == null || vacio(r.email()) || vacio(r.contrasena())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "email y contrasena son obligatorios");
		}
		Usuario u = usuarioRepository.findByEmail(r.email().trim().toLowerCase()).orElse(null);
		if (u == null || !passwordService.matches(r.contrasena(), u.getContrasena())) {
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Credenciales invalidas");
		}
		if (!Boolean.TRUE.equals(u.getActivo())) {
			throw new ApiException(HttpStatus.FORBIDDEN, "La cuenta esta desactivada");
		}
		String codigo = otpService.generarCodigo();
		OtpChallenge c = new OtpChallenge();
		c.setChallengeToken(UUID.randomUUID().toString());
		c.setUsuarioId(u.getId());
		c.setCodigoHash(passwordService.encode(codigo));
		c.setExpiraEn(LocalDateTime.now().plusMinutes(minutosOtp));
		otpRepository.save(c);
		otpService.enviar(u.getEmail(), codigo);
		return new LoginResponse(c.getChallengeToken(), "Enviamos un codigo de 6 digitos a tu correo", minutosOtp * 60);
	}

	public TokenResponse verificarOtp(VerifyOtpRequest r) {
		if (r == null || vacio(r.challengeToken()) || vacio(r.codigo())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "challengeToken y codigo son obligatorios");
		}
		OtpChallenge c = otpRepository.findByChallengeToken(r.challengeToken()).orElse(null);
		if (c == null || Boolean.TRUE.equals(c.getUsado()) || c.getExpiraEn().isBefore(LocalDateTime.now())) {
			throw new ApiException(HttpStatus.UNAUTHORIZED, "El reto no existe, ya se uso o expiro. Inicia sesion de nuevo");
		}
		if (c.getIntentos() >= maxIntentos) {
			throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Demasiados intentos. Inicia sesion de nuevo");
		}
		if (!passwordService.matches(r.codigo().trim(), c.getCodigoHash())) {
			c.setIntentos(c.getIntentos() + 1);
			otpRepository.save(c);
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Codigo incorrecto");
		}
		c.setUsado(true);
		otpRepository.save(c);
		Usuario u = usuarioRepository.findById(c.getUsuarioId())
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
		String token = jwtService.generar(u, "ADULTO");
		return new TokenResponse(token, "Bearer", jwtService.getMinutos(), "ADULTO", resumen(u));
	}
}
