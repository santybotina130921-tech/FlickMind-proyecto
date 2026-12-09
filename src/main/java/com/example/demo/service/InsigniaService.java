package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Usuario;
import com.example.demo.model.UsuarioInsignia;
import com.example.demo.repository.HistorialRepository;
import com.example.demo.repository.InsigniaRepository;
import com.example.demo.repository.ResenaLocacionRepository;
import com.example.demo.repository.ResenaRepository;
import com.example.demo.repository.SalaRepository;
import com.example.demo.repository.UsuarioInsigniaRepository;
import com.example.demo.repository.UsuarioRepository;

/**
 * Gamificacion (RF12): XP, nivel (1 por cada 200 XP) e insignias.
 */
@Service
public class InsigniaService {

	public static final int XP_POR_NIVEL = 200;

	private final UsuarioRepository usuarioRepository;
	private final InsigniaRepository insigniaRepository;
	private final UsuarioInsigniaRepository usuarioInsigniaRepository;
	private final ResenaRepository resenaRepository;
	private final HistorialRepository historialRepository;
	private final SalaRepository salaRepository;
	private final ResenaLocacionRepository resenaLocacionRepository;

	public InsigniaService(UsuarioRepository usuarioRepository, InsigniaRepository insigniaRepository,
			UsuarioInsigniaRepository usuarioInsigniaRepository, ResenaRepository resenaRepository,
			HistorialRepository historialRepository, SalaRepository salaRepository,
			ResenaLocacionRepository resenaLocacionRepository) {
		this.usuarioRepository = usuarioRepository;
		this.insigniaRepository = insigniaRepository;
		this.usuarioInsigniaRepository = usuarioInsigniaRepository;
		this.resenaRepository = resenaRepository;
		this.historialRepository = historialRepository;
		this.salaRepository = salaRepository;
		this.resenaLocacionRepository = resenaLocacionRepository;
	}

	@Transactional
	public void otorgarXp(Integer usuarioId, int xp) {
		Usuario u = usuarioRepository.findById(usuarioId).orElse(null);
		if (u == null) {
			return;
		}
		u.setXp(u.getXp() + xp);
		u.setNivel(1 + u.getXp() / XP_POR_NIVEL);
		usuarioRepository.save(u);
		evaluar(usuarioId);
	}

	@Transactional
	public void evaluar(Integer id) {
		otorgarSi(id, "MARATONISTA", historialRepository.countByUsuarioId(id) >= 10);
		otorgarSi(id, "MENTE_CINEFILA", resenaRepository.countByUsuarioId(id) >= 5);
		otorgarSi(id, "OJO_FOTOGRAFO", resenaRepository.countByUsuarioIdAndFotografiaGreaterThanEqual(id, 9) >= 3);
		otorgarSi(id, "VIAJERO_SETS", resenaLocacionRepository.countByUsuarioId(id) >= 1);
		otorgarSi(id, "VOZ_PUBLICO", resenaRepository.countByUsuarioIdAndAudioUrlIsNotNull(id) >= 1);
		otorgarSi(id, "ANFITRION_VIP", salaRepository.countByAnfitrionId(id) >= 3);
	}

	private void otorgarSi(Integer usuarioId, String codigo, boolean cumple) {
		if (!cumple) {
			return;
		}
		insigniaRepository.findByCodigo(codigo).ifPresent(i -> {
			if (!usuarioInsigniaRepository.existsByUsuarioIdAndInsigniaId(usuarioId, i.getId())) {
				UsuarioInsignia ui = new UsuarioInsignia();
				ui.setUsuarioId(usuarioId);
				ui.setInsigniaId(i.getId());
				usuarioInsigniaRepository.save(ui);
			}
		});
	}
}
