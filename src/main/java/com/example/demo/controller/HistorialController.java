package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.HistorialItem;
import com.example.demo.dto.HistorialRequest;
import com.example.demo.security.Sesion;
import com.example.demo.service.HistorialService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/historial")
@Tag(name = "Historial", description = "Titulos vistos y progreso de reproduccion")
public class HistorialController {

	private final HistorialService historialService;

	public HistorialController(HistorialService historialService) {
		this.historialService = historialService;
	}

	@Operation(summary = "Registrar o actualizar el progreso de reproduccion")
	@PostMapping
	public ResponseEntity<HistorialItem> registrar(@RequestBody HistorialRequest body, HttpServletRequest request) {
		return ResponseEntity.ok(historialService.registrar(Sesion.de(request), body));
	}

	@Operation(summary = "Mi historial reciente (ultimos 20)")
	@GetMapping
	public ResponseEntity<List<HistorialItem>> listar(HttpServletRequest request) {
		return ResponseEntity.ok(historialService.listar(Sesion.de(request)));
	}
}
