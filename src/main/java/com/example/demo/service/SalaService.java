package com.example.demo.service;

import java.security.SecureRandom;
import java.util.Collections;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.demo.dto.SalaDetalle;
import com.example.demo.dto.SalaEstadoRequest;
import com.example.demo.dto.SalaRequest;
import com.example.demo.exception.ApiException;
import com.example.demo.model.MensajeSala;
import com.example.demo.model.Maraton;
import com.example.demo.model.Sala;
import com.example.demo.model.SalaMiembro;
import com.example.demo.repository.MaratonRepository;
import com.example.demo.repository.MensajeSalaRepository;
import com.example.demo.repository.SalaMiembroRepository;
import com.example.demo.repository.SalaRepository;
import com.example.demo.security.Sesion;

@Service
public class SalaService {

	private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

	private final SalaRepository salaRepository;
	private final SalaMiembroRepository miembroRepository;
	private final MensajeSalaRepository mensajeRepository;
	private final MaratonRepository maratonRepository;
	private final PeliculaService peliculaService;
	private final PerfilService perfilService;
	private final InsigniaService insigniaService;
	private final SecureRandom random = new SecureRandom();

	public SalaService(SalaRepository salaRepository, SalaMiembroRepository miembroRepository,
			MensajeSalaRepository mensajeRepository, MaratonRepository maratonRepository,
			PeliculaService peliculaService, PerfilService perfilService, InsigniaService insigniaService) {
		this.salaRepository = salaRepository;
		this.miembroRepository = miembroRepository;
		this.mensajeRepository = mensajeRepository;
		this.maratonRepository = maratonRepository;
		this.peliculaService = peliculaService;
		this.perfilService = perfilService;
		this.insigniaService = insigniaService;
	}

	private String generarCodigo() {
		for (int intento = 0; intento < 10; intento++) {
			StringBuilder sb = new StringBuilder();
			for (int i = 0; i < 8; i++) {
				sb.append(ALFABETO.charAt(random.nextInt(ALFABETO.length())));
			}
			if (salaRepository.findByCodigo(sb.toString()).isEmpty()) {
				return sb.toString();
			}
		}
		throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo generar el codigo de la sala");
	}

	public Sala obtenerEntidad(String codigo) {
		return salaRepository.findByCodigo(codigo == null ? "" : codigo.toUpperCase())
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Sala no encontrada"));
	}

	public boolean esMiembro(Sala sala, Integer usuarioId) {
		return miembroRepository.existsBySalaIdAndUsuarioId(sala.getId(), usuarioId);
	}

	private void agregarMiembro(Sala sala, Integer usuarioId) {
		if (!esMiembro(sala, usuarioId)) {
			SalaMiembro m = new SalaMiembro();
			m.setSalaId(sala.getId());
			m.setUsuarioId(usuarioId);
			miembroRepository.save(m);
		}
	}

	public Sala crear(Sesion s, SalaRequest r) {
		s.exigirAdulto();
		if (r == null || r.nombre() == null || r.nombre().isBlank() || r.peliculaId() == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "nombre y peliculaId son obligatorios");
		}
		peliculaService.exigir(r.peliculaId());
		if (r.maratonId() != null) {
			Maraton m = maratonRepository.findById(r.maratonId())
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Maraton no encontrado"));
			if (!m.getUsuarioId().equals(s.usuarioId()) && !Boolean.TRUE.equals(m.getPublica())) {
				throw new ApiException(HttpStatus.FORBIDDEN, "Ese maraton es privado");
			}
		}
		Sala sala = new Sala();
		sala.setCodigo(generarCodigo());
		sala.setNombre(r.nombre().trim());
		sala.setAnfitrionId(s.usuarioId());
		sala.setPeliculaId(r.peliculaId());
		sala.setMaratonId(r.maratonId());
		Sala guardada = salaRepository.save(sala);
		agregarMiembro(guardada, s.usuarioId());
		insigniaService.otorgarXp(s.usuarioId(), 10);
		return guardada;
	}

	public List<Sala> abiertas() {
		return salaRepository.findByEstadoOrderByCreadoEnDesc("ABIERTA");
	}

	public SalaDetalle detalle(String codigo) {
		Sala sala = obtenerEntidad(codigo);
		return new SalaDetalle(sala, miembroRepository.countBySalaId(sala.getId()));
	}

	public Sala unirse(Sesion s, String codigo) {
		Sala sala = obtenerEntidad(codigo);
		if (!"ABIERTA".equals(sala.getEstado())) {
			throw new ApiException(HttpStatus.CONFLICT, "La sala esta cerrada");
		}
		peliculaService.exigirPermitida(sala.getPeliculaId(), perfilService.permitidas(s));
		agregarMiembro(sala, s.usuarioId());
		return sala;
	}

	public List<MensajeSala> mensajes(Sesion s, String codigo) {
		Sala sala = obtenerEntidad(codigo);
		if (!esMiembro(sala, s.usuarioId())) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Debes unirte a la sala para ver el chat");
		}
		List<MensajeSala> lista = mensajeRepository.findTop50BySalaIdOrderByEnviadoEnDesc(sala.getId());
		Collections.reverse(lista);
		return lista;
	}

	public MensajeSala enviarMensaje(String codigo, Integer usuarioId, String contenido) {
		Sala sala = obtenerEntidad(codigo);
		if (!"ABIERTA".equals(sala.getEstado())) {
			throw new ApiException(HttpStatus.CONFLICT, "La sala esta cerrada");
		}
		if (!esMiembro(sala, usuarioId)) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Debes unirte a la sala para escribir");
		}
		if (contenido == null || contenido.isBlank() || contenido.length() > 500) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "El mensaje debe tener entre 1 y 500 caracteres");
		}
		MensajeSala m = new MensajeSala();
		m.setSalaId(sala.getId());
		m.setUsuarioId(usuarioId);
		m.setContenido(contenido.trim());
		return mensajeRepository.save(m);
	}

	/** Solo el anfitrion controla la reproduccion sincronizada. */
	public Sala actualizarEstado(String codigo, Integer usuarioId, SalaEstadoRequest r) {
		Sala sala = obtenerEntidad(codigo);
		if (!sala.getAnfitrionId().equals(usuarioId)) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Solo el anfitrion controla la reproduccion");
		}
		if (r == null || (r.reproduciendo() == null && r.posicionSeg() == null)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Envia reproduciendo y/o posicionSeg");
		}
		if (r.reproduciendo() != null) {
			sala.setReproduciendo(r.reproduciendo());
		}
		if (r.posicionSeg() != null) {
			if (r.posicionSeg() < 0) {
				throw new ApiException(HttpStatus.BAD_REQUEST, "posicionSeg no puede ser negativa");
			}
			sala.setPosicionSeg(r.posicionSeg());
		}
		return salaRepository.save(sala);
	}

	public Sala cerrar(Sesion s, String codigo) {
		Sala sala = obtenerEntidad(codigo);
		if (!sala.getAnfitrionId().equals(s.usuarioId())) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Solo el anfitrion puede cerrar la sala");
		}
		sala.setEstado("CERRADA");
		sala.setReproduciendo(false);
		return salaRepository.save(sala);
	}
}
