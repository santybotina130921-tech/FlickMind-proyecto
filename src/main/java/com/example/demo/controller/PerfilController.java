package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.ControlParentalRequest;
import com.example.demo.dto.ModoRequest;
import com.example.demo.dto.PerfilResponse;
import com.example.demo.dto.TokenResponse;
import com.example.demo.model.ControlParental;
import com.example.demo.security.Sesion;
import com.example.demo.service.PerfilService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/perfil")
@Tag(name = "Perfil y control parental", description = "Perfil, nivel, insignias, modo Adulto/Kids y PIN de 4 digitos")
public class PerfilController {

	private final PerfilService perfilService;

	public PerfilController(PerfilService perfilService) {
		this.perfilService = perfilService;
	}

	@Operation(summary = "Mi perfil", description = "Datos, nivel, XP, insignias (ganadas y pendientes) y estado del control parental.")
	@GetMapping
	public ResponseEntity<PerfilResponse> perfil(HttpServletRequest request) {
		return ResponseEntity.ok(perfilService.obtener(Sesion.de(request)));
	}

	@Operation(summary = "Cambiar de modo Adulto/Kids", description = "Devuelve un JWT nuevo con el perfil activo. Volver a ADULTO exige el PIN.")
	@PutMapping("/modo")
	public ResponseEntity<TokenResponse> modo(@RequestBody ModoRequest body, HttpServletRequest request) {
		return ResponseEntity.ok(perfilService.cambiarModo(Sesion.de(request), body));
	}

	@Operation(summary = "Configurar control parental", description = "Define o cambia el PIN (4 digitos) y si el perfil Kids permite PG-13. Solo desde el perfil adulto.")
	@PutMapping("/control-parental")
	public ResponseEntity<ControlParental> controlParental(@RequestBody ControlParentalRequest body, HttpServletRequest request) {
		return ResponseEntity.ok(perfilService.configurarControlParental(Sesion.de(request), body));
	}
}
