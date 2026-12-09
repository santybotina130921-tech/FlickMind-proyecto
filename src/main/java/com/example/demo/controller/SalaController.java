package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.MensajeRequest;
import com.example.demo.dto.SalaDetalle;
import com.example.demo.dto.SalaEstadoRequest;
import com.example.demo.dto.SalaRequest;
import com.example.demo.model.MensajeSala;
import com.example.demo.model.Sala;
import com.example.demo.security.Sesion;
import com.example.demo.service.SalaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/salas")
@Tag(name = "Watch Party", description = "Salas para ver en grupo. El tiempo real va por WebSocket en /ws/salas?codigo=XXXX&token=JWT")
public class SalaController {

	private final SalaService salaService;

	public SalaController(SalaService salaService) {
		this.salaService = salaService;
	}

	@Operation(summary = "Crear sala (anfitrion)")
	@PostMapping
	public ResponseEntity<Sala> crear(@RequestBody SalaRequest body, HttpServletRequest request) {
		return new ResponseEntity<>(salaService.crear(Sesion.de(request), body), HttpStatus.CREATED);
	}

	@Operation(summary = "Salas abiertas")
	@GetMapping
	public ResponseEntity<List<Sala>> abiertas(HttpServletRequest request) {
		Sesion.de(request);
		return ResponseEntity.ok(salaService.abiertas());
	}

	@Operation(summary = "Detalle de una sala por codigo")
	@GetMapping("/{codigo}")
	public ResponseEntity<SalaDetalle> detalle(@PathVariable String codigo, HttpServletRequest request) {
		Sesion.de(request);
		return ResponseEntity.ok(salaService.detalle(codigo));
	}

	@Operation(summary = "Unirse a una sala")
	@PostMapping("/{codigo}/unirse")
	public ResponseEntity<Sala> unirse(@PathVariable String codigo, HttpServletRequest request) {
		return ResponseEntity.ok(salaService.unirse(Sesion.de(request), codigo));
	}

	@Operation(summary = "Historial del chat (ultimos 50 mensajes)")
	@GetMapping("/{codigo}/mensajes")
	public ResponseEntity<List<MensajeSala>> mensajes(@PathVariable String codigo, HttpServletRequest request) {
		return ResponseEntity.ok(salaService.mensajes(Sesion.de(request), codigo));
	}

	@Operation(summary = "Enviar mensaje por REST (alternativa al WebSocket)")
	@PostMapping("/{codigo}/mensajes")
	public ResponseEntity<MensajeSala> enviarMensaje(@PathVariable String codigo, @RequestBody MensajeRequest body, HttpServletRequest request) {
		String contenido = body == null ? null : body.contenido();
		return new ResponseEntity<>(salaService.enviarMensaje(codigo, Sesion.de(request).usuarioId(), contenido), HttpStatus.CREATED);
	}

	@Operation(summary = "Actualizar reproduccion (solo anfitrion)", description = "reproduciendo y/o posicionSeg.")
	@PatchMapping("/{codigo}/estado")
	public ResponseEntity<Sala> estado(@PathVariable String codigo, @RequestBody SalaEstadoRequest body, HttpServletRequest request) {
		return ResponseEntity.ok(salaService.actualizarEstado(codigo, Sesion.de(request).usuarioId(), body));
	}

	@Operation(summary = "Cerrar sala (solo anfitrion)")
	@PostMapping("/{codigo}/cerrar")
	public ResponseEntity<Sala> cerrar(@PathVariable String codigo, HttpServletRequest request) {
		return ResponseEntity.ok(salaService.cerrar(Sesion.de(request), codigo));
	}
}
