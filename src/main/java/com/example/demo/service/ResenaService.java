package com.example.demo.service;

import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dto.ResenaRequest;
import com.example.demo.dto.ResumenResenas;
import com.example.demo.exception.ApiException;
import com.example.demo.model.Resena;
import com.example.demo.repository.ResenaRepository;
import com.example.demo.security.Sesion;

@Service
public class ResenaService {

	private final ResenaRepository resenaRepository;
	private final PeliculaService peliculaService;
	private final PerfilService perfilService;
	private final InsigniaService insigniaService;
	private final AlmacenamientoService almacenamiento;

	public ResenaService(ResenaRepository resenaRepository, PeliculaService peliculaService,
			PerfilService perfilService, InsigniaService insigniaService, AlmacenamientoService almacenamiento) {
		this.resenaRepository = resenaRepository;
		this.peliculaService = peliculaService;
		this.perfilService = perfilService;
		this.insigniaService = insigniaService;
		this.almacenamiento = almacenamiento;
	}

	private void validarPuntajes(ResenaRequest r) {
		if (r.guion() == null || r.fotografia() == null || r.bandaSonora() == null || r.actuacion() == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "guion, fotografia, bandaSonora y actuacion son obligatorios");
		}
		for (int p : new int[] { r.guion(), r.fotografia(), r.bandaSonora(), r.actuacion() }) {
			if (p < 1 || p > 10) {
				throw new ApiException(HttpStatus.BAD_REQUEST, "Cada puntaje debe estar entre 1 y 10");
			}
		}
		if (r.audioSegundos() != null && (r.audioSegundos() < 1 || r.audioSegundos() > 60)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "La audio-resena dura maximo 60 segundos");
		}
	}

	public Resena crear(Sesion s, ResenaRequest r) {
		if (r == null || r.peliculaId() == null || r.peliculaId().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "peliculaId es obligatorio");
		}
		validarPuntajes(r);
		Set<String> permitidas = perfilService.permitidas(s);
		peliculaService.exigirPermitida(r.peliculaId(), permitidas);
		if (resenaRepository.existsByUsuarioIdAndPeliculaId(s.usuarioId(), r.peliculaId())) {
			throw new ApiException(HttpStatus.CONFLICT, "Ya publicaste una resena de esta pelicula (usa PUT para editarla)");
		}
		Resena res = new Resena();
		res.setUsuarioId(s.usuarioId());
		res.setPeliculaId(r.peliculaId());
		aplicar(res, r);
		Resena guardada = resenaRepository.save(res);
		insigniaService.otorgarXp(s.usuarioId(), 20);
		return guardada;
	}

	private void aplicar(Resena res, ResenaRequest r) {
		res.setGuion(r.guion());
		res.setFotografia(r.fotografia());
		res.setBandaSonora(r.bandaSonora());
		res.setActuacion(r.actuacion());
		res.setComentario(r.comentario());
		res.setTranscripcion(r.transcripcion());
		res.setAudioSegundos(r.audioSegundos());
	}

	public Resena exigir(Integer id) {
		return resenaRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Resena no encontrada"));
	}

	public Resena actualizar(Sesion s, Integer id, ResenaRequest r) {
		Resena res = exigir(id);
		if (!res.getUsuarioId().equals(s.usuarioId())) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Solo puedes editar tus propias resenas");
		}
		validarPuntajes(r);
		aplicar(res, r);
		return resenaRepository.save(res);
	}

	/** El autor o un administrador (moderacion) pueden eliminar. */
	public void eliminar(Sesion s, Integer id) {
		Resena res = exigir(id);
		if (!res.getUsuarioId().equals(s.usuarioId()) && !s.esAdmin()) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Solo puedes eliminar tus propias resenas");
		}
		resenaRepository.deleteById(id);
	}

	public List<Resena> delUsuario(Integer usuarioId) {
		return resenaRepository.findByUsuarioIdOrderByCreadoEnDesc(usuarioId);
	}

	private static Double redondear(Object valor) {
		return valor == null ? null : Math.round(((Number) valor).doubleValue() * 10.0) / 10.0;
	}

	public ResumenResenas resumen(String peliculaId) {
		peliculaService.exigir(peliculaId);
		List<Resena> lista = resenaRepository.findByPeliculaIdOrderByCreadoEnDesc(peliculaId);
		Object[] fila = resenaRepository.promedios(peliculaId).get(0);
		Double guion = redondear(fila[0]);
		Double foto = redondear(fila[1]);
		Double banda = redondear(fila[2]);
		Double actu = redondear(fila[3]);
		Double promedio = guion == null ? null : Math.round(((guion + foto + banda + actu) / 4.0) * 10.0) / 10.0;
		return new ResumenResenas(peliculaId, ((Number) fila[4]).longValue(), guion, foto, banda, actu, promedio, lista);
	}

	public Resena subirAudio(Sesion s, Integer id, MultipartFile archivo, Integer segundos) {
		Resena res = exigir(id);
		if (!res.getUsuarioId().equals(s.usuarioId())) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Solo puedes agregar audio a tus propias resenas");
		}
		if (segundos == null || segundos < 1 || segundos > 60) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "segundos debe estar entre 1 y 60");
		}
		res.setAudioUrl(almacenamiento.guardar(archivo, "audio", "audio/"));
		res.setAudioSegundos(segundos);
		Resena guardada = resenaRepository.save(res);
		insigniaService.otorgarXp(s.usuarioId(), 10);
		return guardada;
	}
}
