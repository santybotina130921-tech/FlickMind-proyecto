package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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

import com.example.demo.dto.ReproduccionInfo;
import com.example.demo.model.Pelicula;
import com.example.demo.security.Sesion;
import com.example.demo.service.ImdbService;
import com.example.demo.service.PeliculaService;
import com.example.demo.service.PerfilService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/peliculas")
@Tag(name = "Peliculas", description = "Catalogo de peliculas y series con filtro por clasificacion de edad (perfil Kids)")
public class PeliculaController {

	private final PeliculaService peliculaService;
	private final PerfilService perfilService;
	private final ImdbService imdbService;

	public PeliculaController(PeliculaService peliculaService, PerfilService perfilService, ImdbService imdbService) {
		this.peliculaService = peliculaService;
		this.perfilService = perfilService;
		this.imdbService = imdbService;
	}

	@Operation(summary = "Listar y filtrar el catalogo", description = "Filtros por genero, anio, titulo, clasificacion y tipo. En perfil Kids solo se devuelven los titulos permitidos.")
	@GetMapping
	public ResponseEntity<List<Pelicula>> getAllPeliculas(
			@RequestParam(required = false) String genero, @RequestParam(required = false) Integer anio,
			@RequestParam(required = false) String titulo, @RequestParam(required = false) String clasificacion,
			@RequestParam(required = false) String tipo, HttpServletRequest request) {
		Sesion s = Sesion.de(request);
		List<Pelicula> lista = peliculaService.buscar(genero, anio, titulo, clasificacion, tipo, perfilService.permitidas(s));
		return new ResponseEntity<>(lista, HttpStatus.OK);
	}

	@Operation(summary = "Buscar en IMDb (OMDb o RapidAPI)", description = "Consulta la API externa de IMDb. El resultado se guarda en cache 24 horas.")
	@GetMapping("/imdb/buscar")
	public ResponseEntity<String> buscarImdb(@RequestParam("q") String termino, HttpServletRequest request) {
		Sesion.de(request);
		if (termino == null || termino.isBlank()) {
			throw new IllegalArgumentException("q es obligatorio");
		}
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(imdbService.buscar(termino.trim()));
	}

	@Operation(summary = "Detalle de un titulo en IMDb por su id (tt...)", description = "Requiere OMDB_KEY. Cache de 24 horas.")
	@GetMapping("/imdb/detalle")
	public ResponseEntity<String> detalleImdb(@RequestParam("id") String imdbId, HttpServletRequest request) {
		Sesion.de(request);
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(imdbService.detalle(imdbId.trim()));
	}

	@Operation(summary = "Obtener pelicula por ID (ficha tecnica)")
	@GetMapping("/{id}")
	public ResponseEntity<Pelicula> getPeliculaById(@PathVariable String id, HttpServletRequest request) {
		Sesion s = Sesion.de(request);
		return new ResponseEntity<>(peliculaService.exigirPermitida(id, perfilService.permitidas(s)), HttpStatus.OK);
	}

	@Operation(summary = "Calidades de reproduccion", description = "Devuelve las URLs de video en 480p, 720p y 1080p.")
	@GetMapping("/{id}/reproduccion")
	public ResponseEntity<ReproduccionInfo> reproduccion(@PathVariable String id, HttpServletRequest request) {
		Sesion s = Sesion.de(request);
		Pelicula p = peliculaService.exigirPermitida(id, perfilService.permitidas(s));
		return ResponseEntity.ok(peliculaService.reproduccion(p));
	}

	@Operation(summary = "Crear pelicula (admin)")
	@PostMapping
	public ResponseEntity<?> createPelicula(@RequestBody Pelicula pelicula, HttpServletRequest request) {
		Sesion.de(request).exigirAdmin();
		String error = peliculaService.validar(pelicula);
		if (error != null) {
			return new ResponseEntity<>(Map.of("error", error), HttpStatus.BAD_REQUEST);
		}
		return new ResponseEntity<>(peliculaService.save(pelicula), HttpStatus.CREATED);
	}

	@Operation(summary = "Reemplazar pelicula (PUT, admin)")
	@PutMapping("/{id}")
	public ResponseEntity<?> updatePelicula(@PathVariable String id, @RequestBody Pelicula pelicula, HttpServletRequest request) {
		Sesion.de(request).exigirAdmin();
		String error = peliculaService.validar(pelicula);
		if (error != null) {
			return new ResponseEntity<>(Map.of("error", error), HttpStatus.BAD_REQUEST);
		}
		Pelicula p = peliculaService.update(id, pelicula);
		return p != null ? new ResponseEntity<>(p, HttpStatus.OK)
				: new ResponseEntity<>(Map.of("error", "Pelicula no encontrada"), HttpStatus.NOT_FOUND);
	}

	@Operation(summary = "Actualizar parcialmente (PATCH, admin)")
	@PatchMapping("/{id}")
	public ResponseEntity<?> patchPelicula(@PathVariable String id, @RequestBody Map<String, Object> updates, HttpServletRequest request) {
		Sesion.de(request).exigirAdmin();
		Pelicula p = peliculaService.patch(id, updates);
		return p != null ? new ResponseEntity<>(p, HttpStatus.OK)
				: new ResponseEntity<>(Map.of("error", "Pelicula no encontrada"), HttpStatus.NOT_FOUND);
	}

	@Operation(summary = "Eliminar pelicula (admin)")
	@DeleteMapping("/{id}")
	public ResponseEntity<?> deletePelicula(@PathVariable String id, HttpServletRequest request) {
		Sesion.de(request).exigirAdmin();
		if (peliculaService.findById(id) == null) {
			return new ResponseEntity<>(Map.of("error", "Pelicula no encontrada"), HttpStatus.NOT_FOUND);
		}
		peliculaService.deleteById(id);
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}
}
