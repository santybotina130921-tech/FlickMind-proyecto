package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.example.demo.dto.EstadisticasResponse;
import com.example.demo.dto.EstadisticasResponse.Balance;
import com.example.demo.dto.EstadisticasResponse.ItemConteo;
import com.example.demo.model.Pelicula;
import com.example.demo.repository.HistorialRepository;
import com.example.demo.repository.PeliculaRepository;
import com.example.demo.repository.ResenaRepository;
import com.example.demo.repository.SalaRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.security.Sesion;

@Service
public class EstadisticaService {

	private final ResenaRepository resenaRepository;
	private final HistorialRepository historialRepository;
	private final SalaRepository salaRepository;
	private final PeliculaRepository peliculaRepository;
	private final UsuarioRepository usuarioRepository;

	public EstadisticaService(ResenaRepository resenaRepository, HistorialRepository historialRepository,
			SalaRepository salaRepository, PeliculaRepository peliculaRepository, UsuarioRepository usuarioRepository) {
		this.resenaRepository = resenaRepository;
		this.historialRepository = historialRepository;
		this.salaRepository = salaRepository;
		this.peliculaRepository = peliculaRepository;
		this.usuarioRepository = usuarioRepository;
	}

	private List<ItemConteo> conPorcentaje(List<Object[]> filas, boolean titulos) {
		long max = filas.stream().mapToLong(f -> ((Number) f[1]).longValue()).max().orElse(1);
		List<ItemConteo> lista = new ArrayList<>();
		for (Object[] f : filas) {
			String etiqueta = String.valueOf(f[0]);
			if (titulos) {
				Pelicula p = peliculaRepository.findById(etiqueta).orElse(null);
				etiqueta = p == null ? etiqueta : p.getTitulo();
			}
			long total = ((Number) f[1]).longValue();
			lista.add(new ItemConteo(etiqueta, total, (int) Math.round(total * 100.0 / max)));
		}
		return lista;
	}

	public EstadisticasResponse obtener(Sesion s) {
		List<Object[]> top = resenaRepository.masAnalizadas(PageRequest.of(0, 5));
		if (top.isEmpty()) {
			top = historialRepository.masVistas(PageRequest.of(0, 5));
		}
		List<ItemConteo> masAnalizadas = conPorcentaje(top, true);

		List<Object[]> generos = historialRepository.generosPopulares(PageRequest.of(0, 5));
		List<ItemConteo> generosPopulares;
		if (generos.isEmpty()) {
			Map<String, Long> porGenero = peliculaRepository.findAll().stream()
					.collect(Collectors.groupingBy(Pelicula::getGenero, TreeMap::new, Collectors.counting()));
			List<Object[]> filas = new ArrayList<>();
			porGenero.forEach((g, n) -> filas.add(new Object[] { g, n }));
			filas.sort((a, b) -> Long.compare((Long) b[1], (Long) a[1]));
			generosPopulares = conPorcentaje(filas.stream().limit(5).collect(Collectors.toList()), false);
		} else {
			generosPopulares = conPorcentaje(generos, false);
		}

		long pos = resenaRepository.contarPositivas();
		long neu = resenaRepository.contarNeutras();
		long neg = resenaRepository.contarNegativas();
		long total = pos + neu + neg;
		Balance balance = new Balance(pos, neu, neg, total == 0 ? 0 : (int) Math.round(pos * 100.0 / total));

		Double media = resenaRepository.promedioGeneral();
		Double mediaRedondeada = media == null ? null : Math.round(media * 10.0) / 10.0;
		int nivel = usuarioRepository.findById(s.usuarioId()).map(u -> u.getNivel()).orElse(1);

		return new EstadisticasResponse(resenaRepository.countByCreadoEnAfter(LocalDateTime.now().minusDays(7)),
				mediaRedondeada, salaRepository.countByEstado("ABIERTA"), nivel, masAnalizadas, balance, generosPopulares);
	}
}
