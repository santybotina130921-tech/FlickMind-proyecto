package com.example.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.TokenResponse;
import com.example.demo.dto.UsuarioResumen;
import com.example.demo.dto.VerifyOtpRequest;
import com.example.demo.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticacion", description = "Registro y login seguro en 2 pasos (challenge OTP + JWT)")
@SecurityRequirements
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@Operation(summary = "Registrar usuario", description = "Crea una cuenta con la contrasena cifrada (bcrypt).")
	@PostMapping("/register")
	public ResponseEntity<UsuarioResumen> register(@RequestBody RegisterRequest request) {
		return new ResponseEntity<>(authService.registrar(request), HttpStatus.CREATED);
	}

	@Operation(summary = "Paso 1: login", description = "Valida las credenciales y envia un OTP de 6 digitos al correo. NO entrega el JWT: devuelve un challengeToken.")
	@PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
		return ResponseEntity.ok(authService.login(request));
	}

	@Operation(summary = "Paso 2: verificar OTP", description = "Recibe el challengeToken y el codigo; si coinciden devuelve el JWT (HS256, 2 horas).")
	@PostMapping("/verify-otp")
	public ResponseEntity<TokenResponse> verifyOtp(@RequestBody VerifyOtpRequest request) {
		return ResponseEntity.ok(authService.verificarOtp(request));
	}
}
