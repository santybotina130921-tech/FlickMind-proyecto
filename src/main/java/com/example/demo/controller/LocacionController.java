package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dto.ResenaLocacionRequest;
import com.example.demo.model.Locacion;
import com.example.demo.model.ResenaLocacion;
import com.example.demo.security.Sesion;
import com.example.demo.service.LocacionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/locaciones")
@Tag(name = "CineMap", description = "Locaciones reales de rodaje con opiniones, fotos y audio-resenas")
public class LocacionController {

	private final LocacionService locacionService;

	public LocacionController(LocacionService locacionService) {
		this.locacionService = locacionService;
	}

	@Operation(summary = "Listar locaciones", description = "Opcionalmente filtradas por peliculaId.")
	@GetMapping
	public ResponseEntity<List<Locacion>> listar(@RequestParam(required = false) String peliculaId, HttpServletRequest request) {
		Sesion.de(request);
		return ResponseEntity.ok(locacionService.listar(peliculaId));
	}

	@Operation(summary = "Ficha de una locacion con su pelicula")
	@GetMapping("/{id}")
	public ResponseEntity<Map<String, Object>> ficha(@PathVariable Integer id, HttpServletRequest request) {
		Sesion.de(request);
		return ResponseEntity.ok(locacionService.ficha(id));
	}

	@Operation(summary = "Crear locacion (admin)")
	@PostMapping
	public ResponseEntity<Locacion> crear(@RequestBody Locacion body, HttpServletRequest request) {
		Sesion.de(request).exigirAdmin();
		return new ResponseEntity<>(locacionService.crear(body), HttpStatus.CREATED);
	}

	@Operation(summary = "Actualizar locacion (PUT, admin)")
	@PutMapping("/{id}")
	public ResponseEntity<Locacion> actualizar(@PathVariable Integer id, @RequestBody Locacion body, HttpServletRequest request) {
		Sesion.de(request).exigirAdmin();
		return ResponseEntity.ok(locacionService.actualizar(id, body));
	}

	@Operation(summary = "Eliminar locacion (admin)")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Integer id, HttpServletRequest request) {
		Sesion.de(request).exigirAdmin();
		locacionService.eliminar(id);
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}

	@Operation(summary = "Opiniones de una locacion")
	@GetMapping("/{id}/resenas")
	public ResponseEntity<List<ResenaLocacion>> resenas(@PathVariable Integer id, HttpServletRequest request) {
		Sesion.de(request);
		return ResponseEntity.ok(locacionService.resenas(id));
	}

	@Operation(summary = "Opinar sobre una locacion visitada")
	@PostMapping("/{id}/resenas")
	public ResponseEntity<ResenaLocacion> crearResena(@PathVariable Integer id, @RequestBody ResenaLocacionRequest body, HttpServletRequest request) {
		return new ResponseEntity<>(locacionService.crearResena(Sesion.de(request), id, body), HttpStatus.CREATED);
	}

	@Operation(summary = "Subir foto del sitio a mi opinion (multipart 'archivo')")
	@PostMapping(value = "/resenas/{resenaId}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ResenaLocacion> subirFoto(@PathVariable Integer resenaId, @RequestParam("archivo") MultipartFile archivo, HttpServletRequest request) {
		return ResponseEntity.ok(locacionService.subirFoto(Sesion.de(request), resenaId, archivo));
	}

	@Operation(summary = "Subir audio-resena de la locacion (multipart 'archivo' y 'segundos' hasta 60)")
	@PostMapping(value = "/resenas/{resenaId}/audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ResenaLocacion> subirAudio(@PathVariable Integer resenaId, @RequestParam("archivo") MultipartFile archivo,
			@RequestParam("segundos") Integer segundos, HttpServletRequest request) {
		return ResponseEntity.ok(locacionService.subirAudio(Sesion.de(request), resenaId, archivo, segundos));
	}

	@Operation(summary = "Eliminar una opinion de locacion")
	@DeleteMapping("/resenas/{resenaId}")
	public ResponseEntity<Void> eliminarResena(@PathVariable Integer resenaId, HttpServletRequest request) {
		locacionService.eliminarResena(Sesion.de(request), resenaId);
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}
}
