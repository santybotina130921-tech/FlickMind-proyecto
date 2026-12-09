package com.example.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.CookieRequest;
import com.example.demo.model.ConsentimientoCookies;
import com.example.demo.service.CookieService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/cookies")
@Tag(name = "Cookies", description = "Consentimiento de cookies (GDPR/CCPA), publico: no requiere token")
@SecurityRequirements
public class CookieController {

	private final CookieService cookieService;

	public CookieController(CookieService cookieService) {
		this.cookieService = cookieService;
	}

	@Operation(summary = "Guardar la decision del banner", description = "Si no se envia visitanteId, se genera uno y se devuelve.")
	@PostMapping({"", "/", "/consentimiento"})
	public ResponseEntity<ConsentimientoCookies> registrar(@RequestBody CookieRequest body) {
		return new ResponseEntity<>(cookieService.registrar(body), HttpStatus.CREATED);
	}

	@Operation(summary = "Consultar la ultima decision de un visitante")
	@GetMapping({"", "/", "/consentimiento"})
	public ResponseEntity<ConsentimientoCookies> obtener(@RequestParam String visitanteId) {
		return ResponseEntity.ok(cookieService.obtener(visitanteId));
	}
}
