package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.demo.dto.HistorialItem;
import com.example.demo.dto.HistorialRequest;
import com.example.demo.exception.ApiException;
import com.example.demo.model.Historial;
import com.example.demo.model.Pelicula;
import com.example.demo.repository.HistorialRepository;
import com.example.demo.security.Sesion;

@Service
public class HistorialService {

	private final HistorialRepository historialRepository;
	private final PeliculaService peliculaService;
	private final PerfilService perfilService;
	private final InsigniaService insigniaService;

	public HistorialService(HistorialRepository historialRepository, PeliculaService peliculaService,
			PerfilService perfilService, InsigniaService insigniaService) {
		this.historialRepository = historialRepository;
		this.peliculaService = peliculaService;
		this.perfilService = perfilService;
		this.insigniaService = insigniaService;
	}

	private HistorialItem item(Historial h, Pelicula p) {
		return new HistorialItem(h.getPeliculaId(), p.getTitulo(), p.getPosterUrl(), h.getProgresoSeg(), h.getVistoEn());
	}

	public HistorialItem registrar(Sesion s, HistorialRequest r) {
		if (r == null || r.peliculaId() == null || r.peliculaId().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "peliculaId es obligatorio");
		}
		int progreso = r.progresoSeg() == null ? 0 : r.progresoSeg();
		if (progreso < 0) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "progresoSeg no puede ser negativo");
		}
		Pelicula p = peliculaService.exigirPermitida(r.peliculaId(), perfilService.permitidas(s));
		Historial h = historialRepository.findByUsuarioIdAndPeliculaId(s.usuarioId(), p.getId()).orElse(null);
		boolean nuevo = h == null;
		if (nuevo) {
			h = new Historial();
			h.setUsuarioId(s.usuarioId());
			h.setPeliculaId(p.getId());
		}
		h.setProgresoSeg(progreso);
		h.setVistoEn(LocalDateTime.now());
		historialRepository.save(h);
		if (nuevo) {
			insigniaService.otorgarXp(s.usuarioId(), 5);
		}
		return item(h, p);
	}

	public List<HistorialItem> listar(Sesion s) {
		return historialRepository.findTop20ByUsuarioIdOrderByVistoEnDesc(s.usuarioId()).stream()
				.map(h -> {
					Pelicula p = peliculaService.findById(h.getPeliculaId());
					return p == null ? null : item(h, p);
				})
				.filter(i -> i != null)
				.collect(Collectors.toList());
	}
}
