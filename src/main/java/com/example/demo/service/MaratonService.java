package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.ItemDetalle;
import com.example.demo.dto.MaratonDetalle;
import com.example.demo.dto.MaratonRequest;
import com.example.demo.exception.ApiException;
import com.example.demo.model.Maraton;
import com.example.demo.model.MaratonItem;
import com.example.demo.model.Pelicula;
import com.example.demo.repository.MaratonItemRepository;
import com.example.demo.repository.MaratonRepository;
import com.example.demo.security.Sesion;

@Service
public class MaratonService {

	private final MaratonRepository maratonRepository;
	private final MaratonItemRepository itemRepository;
	private final PeliculaService peliculaService;
	private final PerfilService perfilService;

	public MaratonService(MaratonRepository maratonRepository, MaratonItemRepository itemRepository,
			PeliculaService peliculaService, PerfilService perfilService) {
		this.maratonRepository = maratonRepository;
		this.itemRepository = itemRepository;
		this.peliculaService = peliculaService;
		this.perfilService = perfilService;
	}

	private Maraton exigir(Integer id) {
		return maratonRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Maraton no encontrado"));
	}

	private Maraton exigirPropio(Sesion s, Integer id) {
		Maraton m = exigir(id);
		if (!m.getUsuarioId().equals(s.usuarioId())) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Este maraton no es tuyo");
		}
		return m;
	}

	public Maraton crear(Sesion s, MaratonRequest r) {
		if (r == null || r.nombre() == null || r.nombre().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
		}
		Maraton m = new Maraton();
		m.setUsuarioId(s.usuarioId());
		m.setNombre(r.nombre().trim());
		m.setDescripcion(r.descripcion());
		m.setPublica(Boolean.TRUE.equals(r.publica()));
		return maratonRepository.save(m);
	}

	public List<Maraton> mios(Sesion s) {
		return maratonRepository.findByUsuarioIdOrderByCreadoEnDesc(s.usuarioId());
	}

	public List<Maraton> publicos() {
		return maratonRepository.findByPublicaTrueOrderByCreadoEnDesc();
	}

	public MaratonDetalle detalle(Sesion s, Integer id) {
		Maraton m = exigir(id);
		if (!m.getUsuarioId().equals(s.usuarioId()) && !Boolean.TRUE.equals(m.getPublica())) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Este maraton es privado");
		}
		Set<String> permitidas = perfilService.permitidas(s);
		List<ItemDetalle> items = new ArrayList<>();
		for (MaratonItem it : itemRepository.findByMaratonIdOrderByOrdenAsc(id)) {
			Pelicula p = peliculaService.findById(it.getPeliculaId());
			if (p != null && peliculaService.estaPermitida(p, permitidas)) {
				items.add(new ItemDetalle(it.getId(), it.getOrden(), it.getVisto(), p));
			}
		}
		return new MaratonDetalle(m, items);
	}

	public Maraton reemplazar(Sesion s, Integer id, MaratonRequest r) {
		Maraton m = exigirPropio(s, id);
		if (r == null || r.nombre() == null || r.nombre().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
		}
		m.setNombre(r.nombre().trim());
		m.setDescripcion(r.descripcion());
		m.setPublica(Boolean.TRUE.equals(r.publica()));
		return maratonRepository.save(m);
	}

	/** PATCH: solo cambia los campos enviados (RF10). */
	public Maraton parcial(Sesion s, Integer id, Map<String, Object> updates) {
		Maraton m = exigirPropio(s, id);
		updates.forEach((key, value) -> {
			switch (key) {
			case "nombre":
				if (value == null || ((String) value).isBlank()) {
					throw new IllegalArgumentException("El nombre no puede estar vacio");
				}
				m.setNombre(((String) value).trim());
				break;
			case "descripcion":
				m.setDescripcion((String) value);
				break;
			case "publica":
				m.setPublica((Boolean) value);
				break;
			default:
				break;
			}
		});
		return maratonRepository.save(m);
	}

	@Transactional
	public void eliminar(Sesion s, Integer id) {
		exigirPropio(s, id);
		itemRepository.deleteByMaratonId(id);
		maratonRepository.deleteById(id);
	}

	public MaratonItem agregarItem(Sesion s, Integer id, String peliculaId) {
		exigirPropio(s, id);
		if (peliculaId == null || peliculaId.isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "peliculaId es obligatorio");
		}
		peliculaService.exigirPermitida(peliculaId, perfilService.permitidas(s));
		if (itemRepository.findByMaratonIdAndPeliculaId(id, peliculaId).isPresent()) {
			throw new ApiException(HttpStatus.CONFLICT, "La pelicula ya esta en el maraton");
		}
		MaratonItem it = new MaratonItem();
		it.setMaratonId(id);
		it.setPeliculaId(peliculaId);
		it.setOrden(itemRepository.findByMaratonIdOrderByOrdenAsc(id).size() + 1);
		return itemRepository.save(it);
	}

	public void quitarItem(Sesion s, Integer id, String peliculaId) {
		exigirPropio(s, id);
		MaratonItem it = itemRepository.findByMaratonIdAndPeliculaId(id, peliculaId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "La pelicula no esta en el maraton"));
		itemRepository.deleteById(it.getId());
	}

	public MaratonItem marcarVisto(Sesion s, Integer id, String peliculaId, boolean visto) {
		exigirPropio(s, id);
		MaratonItem it = itemRepository.findByMaratonIdAndPeliculaId(id, peliculaId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "La pelicula no esta en el maraton"));
		it.setVisto(visto);
		return itemRepository.save(it);
	}
}
