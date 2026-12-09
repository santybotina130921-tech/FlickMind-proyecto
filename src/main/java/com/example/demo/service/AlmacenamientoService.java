package com.example.demo.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.exception.ApiException;

/**
 * Guarda audios (audio-resenas) e imagenes (fotos de locaciones) en la carpeta uploads/.
 */
@Service
public class AlmacenamientoService {

	private static final Map<String, String> EXTENSIONES = Map.ofEntries(
			Map.entry("audio/webm", "webm"), Map.entry("audio/ogg", "ogg"), Map.entry("audio/mpeg", "mp3"),
			Map.entry("audio/wav", "wav"), Map.entry("audio/mp4", "m4a"),
			Map.entry("image/jpeg", "jpg"), Map.entry("image/png", "png"), Map.entry("image/webp", "webp"));

	private final String base;

	public AlmacenamientoService(@Value("${flickmind.uploads:uploads}") String base) {
		this.base = base;
	}

	public String guardar(MultipartFile archivo, String subcarpeta, String prefijoMime) {
		if (archivo == null || archivo.isEmpty()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Debes enviar un archivo");
		}
		String tipo = archivo.getContentType() == null ? "" : archivo.getContentType().split(";")[0].trim().toLowerCase();
		String ext = EXTENSIONES.get(tipo);
		if (ext == null || !tipo.startsWith(prefijoMime)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Tipo de archivo no permitido: " + tipo);
		}
		try {
			Path dir = Paths.get(base, subcarpeta).toAbsolutePath();
			Files.createDirectories(dir);
			String nombre = UUID.randomUUID() + "." + ext;
			archivo.transferTo(dir.resolve(nombre));
			return "/uploads/" + subcarpeta + "/" + nombre;
		} catch (IOException e) {
			throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar el archivo");
		}
	}
}
