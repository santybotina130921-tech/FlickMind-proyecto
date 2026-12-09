package com.example.demo.service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.demo.exception.ApiException;

/**
 * Datos de IMDb. Soporta dos origenes, en este orden de prioridad:
 * 1) OMDb (clave gratis por correo, OMDB_KEY): trae datos y calificaciones de IMDb.
 * 2) RapidAPI (RAPIDAPI_KEY): host, ruta y parametro configurables en el .env.
 * Las respuestas se guardan en cache 24 horas (RNF).
 */
@Service
public class ImdbService {

	private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
	private final String omdbKey;
	private final String host;
	private final String key;
	private final String ruta;
	private final String parametro;

	public ImdbService(@Value("${omdb.key:}") String omdbKey, @Value("${imdb.host}") String host,
			@Value("${imdb.key:}") String key, @Value("${imdb.ruta-busqueda}") String ruta,
			@Value("${imdb.parametro-busqueda}") String parametro) {
		this.omdbKey = omdbKey;
		this.host = host;
		this.key = key;
		this.ruta = ruta;
		this.parametro = parametro;
	}

	private static boolean vacio(String s) {
		return s == null || s.isBlank();
	}

	private static String enc(String s) {
		return URLEncoder.encode(s, StandardCharsets.UTF_8);
	}

	@Cacheable(value = "imdb", key = "'s:' + #termino.toLowerCase()")
	public String buscar(String termino) {
		if (!vacio(omdbKey)) {
			return pedir("https://www.omdbapi.com/?apikey=" + enc(omdbKey) + "&s=" + enc(termino), Map.of(), "OMDb");
		}
		if (!vacio(key)) {
			String url = "https://" + host + ruta + "?" + parametro + "=" + enc(termino);
			return pedir(url, Map.of("X-RapidAPI-Key", key, "X-RapidAPI-Host", host), "RapidAPI");
		}
		throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Configura OMDB_KEY (o RAPIDAPI_KEY) en el .env");
	}

	@Cacheable(value = "imdb", key = "'i:' + #imdbId.toLowerCase()")
	public String detalle(String imdbId) {
		if (vacio(omdbKey)) {
			throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "El detalle por ID requiere OMDB_KEY en el .env");
		}
		if (!imdbId.matches("^tt\\d{5,10}$")) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "El id de IMDb debe verse como tt0133093");
		}
		return pedir("https://www.omdbapi.com/?apikey=" + enc(omdbKey) + "&i=" + enc(imdbId) + "&plot=full", Map.of(), "OMDb");
	}

	private String pedir(String url, Map<String, String> cabeceras, String origen) {
		HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10)).GET();
		cabeceras.forEach(b::header);
		try {
			HttpResponse<String> response = client.send(b.build(), HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() >= 400) {
				throw new ApiException(HttpStatus.BAD_GATEWAY,
						origen + " respondio con el codigo " + response.statusCode() + " (revisa la clave o el limite diario)");
			}
			return response.body();
		} catch (IOException e) {
			throw new ApiException(HttpStatus.BAD_GATEWAY, "No se pudo consultar " + origen);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new ApiException(HttpStatus.BAD_GATEWAY, "Consulta a " + origen + " interrumpida");
		}
	}
}
