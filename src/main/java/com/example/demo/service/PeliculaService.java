package com.example.demo.service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.demo.dto.Calidad;
import com.example.demo.dto.ReproduccionInfo;
import com.example.demo.exception.ApiException;
import com.example.demo.model.Pelicula;
import com.example.demo.repository.PeliculaRepository;

@Service
public class PeliculaService {

	public static final Set<String> CLASIFICACIONES = Set.of("G", "PG", "PG-13", "R", "NC-17", "TV-MA");
	public static final Set<String> CLASIFICACIONES_KIDS = Set.of("G", "PG");
	public static final Set<String> TIPOS = Set.of("PELICULA", "SERIE");

	private final PeliculaRepository peliculaRepository;

	public PeliculaService(PeliculaRepository peliculaRepository) {
		this.peliculaRepository = peliculaRepository;
	}

	public String validar(Pelicula p) {
		if (p == null) {
			return "La pelicula es obligatoria";
		}
		if (p.getTitulo() == null || p.getTitulo().isBlank()) {
			return "El titulo es obligatorio";
		}
		if (p.getGenero() == null || p.getGenero().isBlank()) {
			return "El genero es obligatorio";
		}
		if (p.getTipo() == null || !TIPOS.contains(p.getTipo())) {
			return "tipo invalido. Use: " + TIPOS;
		}
		if (p.getClasificacion() == null || !CLASIFICACIONES.contains(p.getClasificacion())) {
			return "Clasificacion invalida. Use: " + CLASIFICACIONES;
		}
		if (p.getAnio() < 1888 || p.getAnio() > 2100) {
			return "El anio no es valido";
		}
		if (p.getRating() < 0 || p.getRating() > 10) {
			return "El rating debe estar entre 0 y 10";
		}
		return null;
	}

	/** permitidas = null significa sin restriccion (perfil adulto). */
	public List<Pelicula> buscar(String genero, Integer anio, String titulo, String clasificacion, String tipo,
			Set<String> permitidas) {
		return peliculaRepository.findAll().stream()
				.filter(p -> genero == null || p.getGenero().equalsIgnoreCase(genero))
				.filter(p -> anio == null || p.getAnio() == anio)
				.filter(p -> titulo == null || p.getTitulo().toLowerCase().contains(titulo.toLowerCase()))
				.filter(p -> clasificacion == null || p.getClasificacion().equalsIgnoreCase(clasificacion))
				.filter(p -> tipo == null || p.getTipo().equalsIgnoreCase(tipo))
				.filter(p -> permitidas == null || permitidas.contains(p.getClasificacion()))
				.sorted(Comparator.comparingDouble(Pelicula::getRating).reversed())
				.collect(Collectors.toList());
	}

	public Pelicula findById(String id) {
		return peliculaRepository.findById(id).orElse(null);
	}

	public Pelicula exigir(String id) {
		Pelicula p = findById(id);
		if (p == null) {
			throw new ApiException(HttpStatus.NOT_FOUND, "Pelicula no encontrada");
		}
		return p;
	}

	public boolean estaPermitida(Pelicula p, Set<String> permitidas) {
		return permitidas == null || permitidas.contains(p.getClasificacion());
	}

	public Pelicula exigirPermitida(String id, Set<String> permitidas) {
		Pelicula p = exigir(id);
		if (!estaPermitida(p, permitidas)) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Contenido no permitido en el perfil Kids (" + p.getClasificacion() + ")");
		}
		return p;
	}

	public Pelicula save(Pelicula pelicula) {
		pelicula.setId(UUID.randomUUID().toString());
		return peliculaRepository.save(pelicula);
	}

	public Pelicula update(String id, Pelicula pelicula) {
		if (!peliculaRepository.existsById(id)) {
			return null;
		}
		pelicula.setId(id);
		return peliculaRepository.save(pelicula);
	}

	public Pelicula patch(String id, Map<String, Object> updates) {
		Pelicula p = peliculaRepository.findById(id).orElse(null);
		if (p == null) {
			return null;
		}
		updates.forEach((key, value) -> {
			switch (key) {
			case "titulo":
				p.setTitulo((String) value);
				break;
			case "genero":
				p.setGenero((String) value);
				break;
			case "tipo":
				p.setTipo((String) value);
				break;
			case "anio":
				p.setAnio(((Number) value).intValue());
				break;
			case "clasificacion":
				p.setClasificacion((String) value);
				break;
			case "rating":
				p.setRating(((Number) value).doubleValue());
				break;
			case "director":
				p.setDirector((String) value);
				break;
			case "reparto":
				p.setReparto((String) value);
				break;
			case "sinopsis":
				p.setSinopsis((String) value);
				break;
			case "posterUrl":
				p.setPosterUrl((String) value);
				break;
			case "duracionMin":
				p.setDuracionMin(((Number) value).intValue());
				break;
			case "videoUrl":
				p.setVideoUrl((String) value);
				break;
			default:
				break;
			}
		});
		String error = validar(p);
		if (error != null) {
			throw new IllegalArgumentException(error);
		}
		return peliculaRepository.save(p);
	}

	public void deleteById(String id) {
		peliculaRepository.deleteById(id);
	}

	/** Calidades de video disponibles (RNF: 480p, 720p y 1080p). */
	public ReproduccionInfo reproduccion(Pelicula p) {
		if (p.getVideoUrl() == null || p.getVideoUrl().isBlank()) {
			throw new ApiException(HttpStatus.NOT_FOUND, "Este titulo todavia no tiene video");
		}
		List<Calidad> calidades = List.of("480p", "720p", "1080p").stream()
				.map(c -> new Calidad(c, p.getVideoUrl().replace("{calidad}", c)))
				.collect(Collectors.toList());
		return new ReproduccionInfo(p.getId(), p.getTitulo(), calidades, true);
	}
}
