package com.example.demo.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.demo.dto.ControlParentalRequest;
import com.example.demo.dto.InsigniaEstado;
import com.example.demo.dto.ModoRequest;
import com.example.demo.dto.PerfilResponse;
import com.example.demo.dto.TokenResponse;
import com.example.demo.exception.ApiException;
import com.example.demo.model.ControlParental;
import com.example.demo.model.Insignia;
import com.example.demo.model.Usuario;
import com.example.demo.model.UsuarioInsignia;
import com.example.demo.repository.ControlParentalRepository;
import com.example.demo.repository.InsigniaRepository;
import com.example.demo.repository.UsuarioInsigniaRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.security.JwtService;
import com.example.demo.security.PasswordService;
import com.example.demo.security.Sesion;

@Service
public class PerfilService {

	private final UsuarioRepository usuarioRepository;
	private final ControlParentalRepository controlRepository;
	private final InsigniaRepository insigniaRepository;
	private final UsuarioInsigniaRepository usuarioInsigniaRepository;
	private final PasswordService passwordService;
	private final JwtService jwtService;

	public PerfilService(UsuarioRepository usuarioRepository, ControlParentalRepository controlRepository,
			InsigniaRepository insigniaRepository, UsuarioInsigniaRepository usuarioInsigniaRepository,
			PasswordService passwordService, JwtService jwtService) {
		this.usuarioRepository = usuarioRepository;
		this.controlRepository = controlRepository;
		this.insigniaRepository = insigniaRepository;
		this.usuarioInsigniaRepository = usuarioInsigniaRepository;
		this.passwordService = passwordService;
		this.jwtService = jwtService;
	}

	private Usuario usuario(Integer id) {
		return usuarioRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
	}

	/** Clasificaciones visibles en el perfil Kids de este usuario (G y PG, y PG-13 si el adulto lo permitio). */
	public Set<String> clasificacionesKids(Integer usuarioId) {
		Set<String> permitidas = new HashSet<>(PeliculaService.CLASIFICACIONES_KIDS);
		controlRepository.findById(usuarioId).ifPresent(cp -> {
			if (Boolean.TRUE.equals(cp.getPermitePg13())) {
				permitidas.add("PG-13");
			}
		});
		return permitidas;
	}

	/** null = sin restriccion (perfil adulto). */
	public Set<String> permitidas(Sesion s) {
		return s.esKids() ? clasificacionesKids(s.usuarioId()) : null;
	}

	public PerfilResponse obtener(Sesion s) {
		Usuario u = usuario(s.usuarioId());
		ControlParental cp = controlRepository.findById(u.getId()).orElse(null);
		Set<Integer> propias = usuarioInsigniaRepository.findByUsuarioId(u.getId()).stream()
				.map(UsuarioInsignia::getInsigniaId).collect(Collectors.toSet());
		List<InsigniaEstado> insignias = insigniaRepository.findAll().stream()
				.map(i -> new InsigniaEstado(i, propias.contains(i.getId())))
				.collect(Collectors.toList());
		int faltante = u.getNivel() * InsigniaService.XP_POR_NIVEL - u.getXp();
		return new PerfilResponse(AuthService.resumen(u), s.perfil(),
				cp != null && cp.getPinHash() != null, cp != null && Boolean.TRUE.equals(cp.getPermitePg13()),
				Math.max(faltante, 0), insignias);
	}

	public TokenResponse cambiarModo(Sesion s, ModoRequest r) {
		if (r == null || r.modo() == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "modo es obligatorio (ADULTO o KIDS)");
		}
		Usuario u = usuario(s.usuarioId());
		String modo = r.modo().trim().toUpperCase();
		if (modo.equals("KIDS")) {
			ControlParental cp = controlRepository.findById(u.getId()).orElse(null);
			if (cp == null || cp.getPinHash() == null) {
				throw new ApiException(HttpStatus.BAD_REQUEST, "Configura un PIN de 4 digitos antes de activar el perfil Kids");
			}
		} else if (modo.equals("ADULTO")) {
			if (s.esKids()) {
				ControlParental cp = controlRepository.findById(u.getId()).orElse(null);
				if (r.pin() == null || cp == null || !passwordService.matches(r.pin(), cp.getPinHash())) {
					throw new ApiException(HttpStatus.FORBIDDEN, "PIN incorrecto");
				}
			}
		} else {
			throw new ApiException(HttpStatus.BAD_REQUEST, "modo invalido (ADULTO o KIDS)");
		}
		String token = jwtService.generar(u, modo);
		return new TokenResponse(token, "Bearer", jwtService.getMinutos(), modo, AuthService.resumen(u));
	}

	public ControlParental configurarControlParental(Sesion s, ControlParentalRequest r) {
		s.exigirAdulto();
		if (r == null || (r.pin() == null && r.permitePg13() == null)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Envia pin y/o permitePg13");
		}
		ControlParental cp = controlRepository.findById(s.usuarioId()).orElseGet(() -> {
			ControlParental nuevo = new ControlParental();
			nuevo.setUsuarioId(s.usuarioId());
			return nuevo;
		});
		if (r.pin() != null) {
			if (!r.pin().matches("^\\d{4}$")) {
				throw new ApiException(HttpStatus.BAD_REQUEST, "El PIN debe ser numerico de 4 digitos");
			}
			if (cp.getPinHash() != null && !passwordService.matches(r.pinActual(), cp.getPinHash())) {
				throw new ApiException(HttpStatus.FORBIDDEN, "pinActual incorrecto");
			}
			cp.setPinHash(passwordService.encode(r.pin()));
		}
		if (r.permitePg13() != null) {
			cp.setPermitePg13(r.permitePg13());
		}
		return controlRepository.save(cp);
	}
}
