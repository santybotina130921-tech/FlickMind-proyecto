package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.MaratonDetalle;
import com.example.demo.dto.MaratonItemRequest;
import com.example.demo.dto.MaratonRequest;
import com.example.demo.model.Maraton;
import com.example.demo.model.MaratonItem;
import com.example.demo.security.Sesion;
import com.example.demo.service.MaratonService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/maratones")
@Tag(name = "Maratones", description = "Listas de peliculas para ver en conjunto, con edicion parcial")
public class MaratonController {

	private final MaratonService maratonService;

	public MaratonController(MaratonService maratonService) {
		this.maratonService = maratonService;
	}

	@Operation(summary = "Crear maraton")
	@PostMapping
	public ResponseEntity<Maraton> crear(@RequestBody MaratonRequest body, HttpServletRequest request) {
		return new ResponseEntity<>(maratonService.crear(Sesion.de(request), body), HttpStatus.CREATED);
	}

	@Operation(summary = "Mis maratones")
	@GetMapping
	public ResponseEntity<List<Maraton>> mios(HttpServletRequest request) {
		return ResponseEntity.ok(maratonService.mios(Sesion.de(request)));
	}

	@Operation(summary = "Maratones publicos de la comunidad")
	@GetMapping("/publicos")
	public ResponseEntity<List<Maraton>> publicos(HttpServletRequest request) {
		Sesion.de(request);
		return ResponseEntity.ok(maratonService.publicos());
	}

	@Operation(summary = "Detalle de un maraton con sus peliculas")
	@GetMapping("/{id}")
	public ResponseEntity<MaratonDetalle> detalle(@PathVariable Integer id, HttpServletRequest request) {
		return ResponseEntity.ok(maratonService.detalle(Sesion.de(request), id));
	}

	@Operation(summary = "Reemplazar maraton (PUT)")
	@PutMapping("/{id}")
	public ResponseEntity<Maraton> reemplazar(@PathVariable Integer id, @RequestBody MaratonRequest body, HttpServletRequest request) {
		return ResponseEntity.ok(maratonService.reemplazar(Sesion.de(request), id, body));
	}

	@Operation(summary = "Edicion parcial del maraton (PATCH)", description = "Cambia solo los campos enviados: nombre, descripcion, publica.")
	@PatchMapping("/{id}")
	public ResponseEntity<Maraton> parcial(@PathVariable Integer id, @RequestBody Map<String, Object> updates, HttpServletRequest request) {
		return ResponseEntity.ok(maratonService.parcial(Sesion.de(request), id, updates));
	}

	@Operation(summary = "Eliminar maraton")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Integer id, HttpServletRequest request) {
		maratonService.eliminar(Sesion.de(request), id);
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}

	@Operation(summary = "Agregar pelicula al maraton")
	@PostMapping("/{id}/items")
	public ResponseEntity<MaratonItem> agregarItem(@PathVariable Integer id, @RequestBody MaratonItemRequest body, HttpServletRequest request) {
		String peliculaId = body == null ? null : body.peliculaId();
		return new ResponseEntity<>(maratonService.agregarItem(Sesion.de(request), id, peliculaId), HttpStatus.CREATED);
	}

	@Operation(summary = "Marcar pelicula como vista o no vista")
	@PatchMapping("/{id}/items/{peliculaId}")
	public ResponseEntity<MaratonItem> marcarVisto(@PathVariable Integer id, @PathVariable String peliculaId,
			@RequestParam boolean visto, HttpServletRequest request) {
		return ResponseEntity.ok(maratonService.marcarVisto(Sesion.de(request), id, peliculaId, visto));
	}

	@Operation(summary = "Quitar pelicula del maraton")
	@DeleteMapping("/{id}/items/{peliculaId}")
	public ResponseEntity<Void> quitarItem(@PathVariable Integer id, @PathVariable String peliculaId, HttpServletRequest request) {
		maratonService.quitarItem(Sesion.de(request), id, peliculaId);
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}
}
