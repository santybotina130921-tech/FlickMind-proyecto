package com.example.demo.controller;

import java.util.List;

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

import com.example.demo.dto.ResenaRequest;
import com.example.demo.dto.ResumenResenas;
import com.example.demo.model.Resena;
import com.example.demo.security.Sesion;
import com.example.demo.service.ResenaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/resenas")
@Tag(name = "Resenas", description = "Resenas tecnicas por aspecto (guion, fotografia, banda sonora, actuacion) y audio-resenas")
public class ResenaController {

	private final ResenaService resenaService;

	public ResenaController(ResenaService resenaService) {
		this.resenaService = resenaService;
	}

	@Operation(summary = "Publicar resena tecnica")
	@PostMapping
	public ResponseEntity<Resena> crear(@RequestBody ResenaRequest body, HttpServletRequest request) {
		return new ResponseEntity<>(resenaService.crear(Sesion.de(request), body), HttpStatus.CREATED);
	}

	@Operation(summary = "Resenas de una pelicula con promedios por aspecto")
	@GetMapping("/pelicula/{peliculaId}")
	public ResponseEntity<ResumenResenas> porPelicula(@PathVariable String peliculaId, HttpServletRequest request) {
		Sesion.de(request);
		return ResponseEntity.ok(resenaService.resumen(peliculaId));
	}

	@Operation(summary = "Mis resenas")
	@GetMapping("/mias")
	public ResponseEntity<List<Resena>> mias(HttpServletRequest request) {
		return ResponseEntity.ok(resenaService.delUsuario(Sesion.de(request).usuarioId()));
	}

	@Operation(summary = "Obtener una resena por ID")
	@GetMapping("/{id}")
	public ResponseEntity<Resena> obtener(@PathVariable Integer id, HttpServletRequest request) {
		Sesion.de(request);
		return ResponseEntity.ok(resenaService.exigir(id));
	}

	@Operation(summary = "Editar mi resena (PUT)")
	@PutMapping("/{id}")
	public ResponseEntity<Resena> actualizar(@PathVariable Integer id, @RequestBody ResenaRequest body, HttpServletRequest request) {
		return ResponseEntity.ok(resenaService.actualizar(Sesion.de(request), id, body));
	}

	@Operation(summary = "Eliminar resena", description = "La elimina su autor o un administrador (moderacion).")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Integer id, HttpServletRequest request) {
		resenaService.eliminar(Sesion.de(request), id);
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}

	@Operation(summary = "Subir audio-resena (maximo 60 s)", description = "multipart/form-data con 'archivo' (audio) y 'segundos'. La transcripcion se envia en el POST/PUT de la resena.")
	@PostMapping(value = "/{id}/audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<Resena> subirAudio(@PathVariable Integer id, @RequestParam("archivo") MultipartFile archivo,
			@RequestParam("segundos") Integer segundos, HttpServletRequest request) {
		return ResponseEntity.ok(resenaService.subirAudio(Sesion.de(request), id, archivo, segundos));
	}
}
