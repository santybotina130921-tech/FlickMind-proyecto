package com.example.demo.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dto.ResenaLocacionRequest;
import com.example.demo.exception.ApiException;
import com.example.demo.model.Locacion;
import com.example.demo.model.ResenaLocacion;
import com.example.demo.repository.LocacionRepository;
import com.example.demo.repository.ResenaLocacionRepository;
import com.example.demo.security.Sesion;

@Service
public class LocacionService {

	private final LocacionRepository locacionRepository;
	private final ResenaLocacionRepository resenaRepository;
	private final PeliculaService peliculaService;
	private final InsigniaService insigniaService;
	private final AlmacenamientoService almacenamiento;

	public LocacionService(LocacionRepository locacionRepository, ResenaLocacionRepository resenaRepository,
			PeliculaService peliculaService, InsigniaService insigniaService, AlmacenamientoService almacenamiento) {
		this.locacionRepository = locacionRepository;
		this.resenaRepository = resenaRepository;
		this.peliculaService = peliculaService;
		this.insigniaService = insigniaService;
		this.almacenamiento = almacenamiento;
	}

	public List<Locacion> listar(String peliculaId) {
		return peliculaId == null ? locacionRepository.findAll() : locacionRepository.findByPeliculaId(peliculaId);
	}

	public Locacion exigir(Integer id) {
		return locacionRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Locacion no encontrada"));
	}

	private void validar(Locacion l) {
		if (l.getPeliculaId() == null || l.getNombre() == null || l.getNombre().isBlank()
				|| l.getLatitud() == null || l.getLongitud() == null) {
			throw new IllegalArgumentException("peliculaId, nombre, latitud y longitud son obligatorios");
		}
		if (l.getLatitud() < -90 || l.getLatitud() > 90 || l.getLongitud() < -180 || l.getLongitud() > 180) {
			throw new IllegalArgumentException("Coordenadas fuera de rango");
		}
		peliculaService.exigir(l.getPeliculaId());
	}

	public Locacion crear(Locacion l) {
		validar(l);
		l.setId(null);
		return locacionRepository.save(l);
	}

	public Locacion actualizar(Integer id, Locacion nueva) {
		exigir(id);
		validar(nueva);
		nueva.setId(id);
		return locacionRepository.save(nueva);
	}

	public void eliminar(Integer id) {
		exigir(id);
		locacionRepository.deleteById(id);
	}

	public List<ResenaLocacion> resenas(Integer locacionId) {
		exigir(locacionId);
		return resenaRepository.findByLocacionIdOrderByCreadoEnDesc(locacionId);
	}

	public ResenaLocacion crearResena(Sesion s, Integer locacionId, ResenaLocacionRequest r) {
		exigir(locacionId);
		if (r == null || r.calificacion() == null || r.calificacion() < 1 || r.calificacion() > 5) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "calificacion debe estar entre 1 y 5");
		}
		ResenaLocacion rl = new ResenaLocacion();
		rl.setLocacionId(locacionId);
		rl.setUsuarioId(s.usuarioId());
		rl.setCalificacion(r.calificacion());
		rl.setComentario(r.comentario());
		rl.setTranscripcion(r.transcripcion());
		ResenaLocacion guardada = resenaRepository.save(rl);
		insigniaService.otorgarXp(s.usuarioId(), 15);
		return guardada;
	}

	private ResenaLocacion propia(Sesion s, Integer resenaId) {
		ResenaLocacion rl = resenaRepository.findById(resenaId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Resena de locacion no encontrada"));
		if (!rl.getUsuarioId().equals(s.usuarioId())) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Solo puedes modificar tus propias resenas");
		}
		return rl;
	}

	public ResenaLocacion subirFoto(Sesion s, Integer resenaId, MultipartFile archivo) {
		ResenaLocacion rl = propia(s, resenaId);
		rl.setFotoUrl(almacenamiento.guardar(archivo, "fotos", "image/"));
		return resenaRepository.save(rl);
	}

	public ResenaLocacion subirAudio(Sesion s, Integer resenaId, MultipartFile archivo, Integer segundos) {
		ResenaLocacion rl = propia(s, resenaId);
		if (segundos == null || segundos < 1 || segundos > 60) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "segundos debe estar entre 1 y 60");
		}
		rl.setAudioUrl(almacenamiento.guardar(archivo, "audio", "audio/"));
		return resenaRepository.save(rl);
	}

	public void eliminarResena(Sesion s, Integer resenaId) {
		ResenaLocacion rl = resenaRepository.findById(resenaId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Resena de locacion no encontrada"));
		if (!rl.getUsuarioId().equals(s.usuarioId()) && !s.esAdmin()) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Solo puedes eliminar tus propias resenas");
		}
		resenaRepository.deleteById(resenaId);
	}

	public Map<String, Object> ficha(Integer id) {
		Locacion l = exigir(id);
		return Map.of("locacion", l, "pelicula", peliculaService.exigir(l.getPeliculaId()));
	}
}
