package com.example.demo.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.demo.dto.MoodMatchResponse;
import com.example.demo.dto.Recomendacion;
import com.example.demo.exception.ApiException;
import com.example.demo.model.Pelicula;
import com.example.demo.repository.PeliculaRepository;
import com.example.demo.security.Texto;

/**
 * MoodMatch: interpreta una descripcion libre, detecta estados de animo por palabras clave
 * y puntua el catalogo segun el genero y el rating. Es un motor de reglas: mas adelante se
 * puede reemplazar por una llamada a un modelo de IA sin cambiar el controlador.
 */
@Service
public class MoodMatchService {

	private static final Map<String, List<String>> PALABRAS = new LinkedHashMap<>();
	private static final Map<String, List<String>> GENEROS = new LinkedHashMap<>();

	static {
		PALABRAS.put("ANIMADO", List.of("animo", "alegre", "feliz", "divertid", "risa", "reir", "comedia", "colores", "luminos", "levante", "contento", "energia"));
		PALABRAS.put("RELAJADO", List.of("tranquil", "relaj", "calma", "paz", "descans", "suave", "cansad", "pesada"));
		PALABRAS.put("REFLEXIVO", List.of("pensar", "reflexi", "profund", "filosof", "memoria", "identidad", "sentido"));
		PALABRAS.put("NOSTALGICO", List.of("nostalg", "recuerdo", "infancia", "antigu", "pasado"));
		PALABRAS.put("EMOCIONANTE", List.of("adrenalina", "accion", "emocion", "intens", "ritmo", "aventura", "explosi"));
		PALABRAS.put("MIEDO", List.of("terror", "miedo", "susto", "oscur", "tension", "suspenso"));
		PALABRAS.put("ROMANTICO", List.of("amor", "romanc", "pareja", "enamor"));
		PALABRAS.put("MISTERIO", List.of("misterio", "intriga", "detective", "enigma"));

		GENEROS.put("ANIMADO", List.of("animacion", "comedia", "aventura"));
		GENEROS.put("RELAJADO", List.of("animacion", "drama", "comedia"));
		GENEROS.put("REFLEXIVO", List.of("drama", "sci-fi", "misterio"));
		GENEROS.put("NOSTALGICO", List.of("drama", "animacion", "road movie"));
		GENEROS.put("EMOCIONANTE", List.of("accion", "aventura", "thriller"));
		GENEROS.put("MIEDO", List.of("terror", "thriller", "misterio", "noir"));
		GENEROS.put("ROMANTICO", List.of("drama", "comedia", "road movie"));
		GENEROS.put("MISTERIO", List.of("misterio", "thriller", "noir"));
	}

	private static final Set<String> CLASIFICACIONES_SUAVES = Set.of("G", "PG", "PG-13");

	private final PeliculaRepository peliculaRepository;

	public MoodMatchService(PeliculaRepository peliculaRepository) {
		this.peliculaRepository = peliculaRepository;
	}

	/** permitidasKids = null en perfil adulto. */
	public MoodMatchResponse recomendar(String descripcion, Set<String> permitidasKids) {
		if (descripcion == null || descripcion.trim().length() < 3 || descripcion.length() > 500) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "La descripcion debe tener entre 3 y 500 caracteres");
		}
		String txt = Texto.normalizar(descripcion);

		Map<String, Integer> aciertos = new HashMap<>();
		PALABRAS.forEach((estado, palabras) -> {
			int n = (int) palabras.stream().filter(txt::contains).count();
			if (n > 0) {
				aciertos.put(estado, n);
			}
		});
		List<String> estados = aciertos.entrySet().stream()
				.sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
				.map(Map.Entry::getKey).collect(Collectors.toList());

		boolean suave = txt.contains("sin violencia") || txt.contains("sin miedo") || txt.contains("familia")
				|| txt.contains("para ninos") || txt.contains("apto para todos");

		Map<String, Double> peso = new HashMap<>();
		aciertos.forEach((estado, n) -> {
			List<String> gs = GENEROS.get(estado);
			for (int j = 0; j < gs.size(); j++) {
				peso.merge(gs.get(j), n * (1.0 - j * 0.25), Double::sum);
			}
		});
		double maximo = peso.values().stream().mapToDouble(Double::doubleValue).max().orElse(0);

		List<Recomendacion> resultados = new ArrayList<>();
		for (Pelicula p : peliculaRepository.findAll()) {
			if (permitidasKids != null && !permitidasKids.contains(p.getClasificacion())) {
				continue;
			}
			if (suave && (!CLASIFICACIONES_SUAVES.contains(p.getClasificacion()) || Texto.normalizar(p.getGenero()).equals("terror"))) {
				continue;
			}
			double g = maximo > 0 ? peso.getOrDefault(Texto.normalizar(p.getGenero()), 0.0) / maximo : 0;
			int afinidad = maximo > 0
					? (int) Math.round(100 * (0.75 * g + 0.25 * (p.getRating() / 10.0)))
					: (int) Math.round(p.getRating() * 10);
			resultados.add(new Recomendacion(p, afinidad));
		}
		resultados.sort(Comparator.comparingInt(Recomendacion::afinidad).reversed()
				.thenComparing((Recomendacion x) -> x.pelicula().getRating(), Comparator.reverseOrder()));
		List<Recomendacion> top = resultados.stream().limit(6).collect(Collectors.toList());

		String nota = estados.isEmpty()
				? "No detecte un estado de animo claro, asi que te muestro lo mejor valorado del catalogo."
				: "Estados detectados: " + String.join(", ", estados) + (suave ? ". Evite contenido violento o de terror." : ".");
		return new MoodMatchResponse(estados, top, nota);
	}
}
