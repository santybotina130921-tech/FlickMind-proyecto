package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.EstadisticasResponse;
import com.example.demo.security.Sesion;
import com.example.demo.service.EstadisticaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/estadisticas")
@Tag(name = "Dashboard", description = "Tendencias: producciones mas analizadas, balance de opiniones y generos populares")
public class EstadisticaController {

	private final EstadisticaService estadisticaService;

	public EstadisticaController(EstadisticaService estadisticaService) {
		this.estadisticaService = estadisticaService;
	}

	@Operation(summary = "Datos del dashboard de tendencias")
	@GetMapping
	public ResponseEntity<EstadisticasResponse> obtener(HttpServletRequest request) {
		return ResponseEntity.ok(estadisticaService.obtener(Sesion.de(request)));
	}
}
