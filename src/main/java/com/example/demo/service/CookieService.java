package com.example.demo.service;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.demo.dto.CookieRequest;
import com.example.demo.exception.ApiException;
import com.example.demo.model.ConsentimientoCookies;
import com.example.demo.repository.ConsentimientoCookiesRepository;

@Service
public class CookieService {

	private final ConsentimientoCookiesRepository repository;

	public CookieService(ConsentimientoCookiesRepository repository) {
		this.repository = repository;
	}

	public ConsentimientoCookies registrar(CookieRequest r) {
		if (r == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Cuerpo requerido");
		}
		String visitante = (r.visitanteId() == null || r.visitanteId().isBlank())
				? UUID.randomUUID().toString() : r.visitanteId().trim();
		if (visitante.length() > 36) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "visitanteId invalido");
		}
		ConsentimientoCookies c = new ConsentimientoCookies();
		c.setVisitanteId(visitante);
		c.setAnaliticas(Boolean.TRUE.equals(r.analiticas()));
		c.setSesion(r.sesion() == null || r.sesion());
		return repository.save(c);
	}

	public ConsentimientoCookies obtener(String visitanteId) {
		return repository.findTopByVisitanteIdOrderByCreadoEnDesc(visitanteId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Sin consentimiento registrado: mostrar el banner"));
	}
}
