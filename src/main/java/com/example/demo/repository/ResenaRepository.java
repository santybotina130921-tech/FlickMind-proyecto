package com.example.demo.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.model.*;

@Repository
public interface ResenaRepository extends JpaRepository<Resena, Integer> {
	List<Resena> findByPeliculaIdOrderByCreadoEnDesc(String peliculaId);

	List<Resena> findByUsuarioIdOrderByCreadoEnDesc(Integer usuarioId);

	boolean existsByUsuarioIdAndPeliculaId(Integer usuarioId, String peliculaId);

	long countByUsuarioId(Integer usuarioId);

	long countByUsuarioIdAndAudioUrlIsNotNull(Integer usuarioId);

	long countByUsuarioIdAndFotografiaGreaterThanEqual(Integer usuarioId, Integer fotografia);

	long countByCreadoEnAfter(LocalDateTime desde);

	@Query("SELECT AVG(r.guion), AVG(r.fotografia), AVG(r.bandaSonora), AVG(r.actuacion), COUNT(r) FROM Resena r WHERE r.peliculaId = :peliculaId")
	List<Object[]> promedios(@Param("peliculaId") String peliculaId);

	@Query("SELECT r.peliculaId, COUNT(r) FROM Resena r GROUP BY r.peliculaId ORDER BY COUNT(r) DESC")
	List<Object[]> masAnalizadas(Pageable pageable);

	@Query("SELECT AVG((r.guion + r.fotografia + r.bandaSonora + r.actuacion) / 4.0) FROM Resena r")
	Double promedioGeneral();

	@Query("SELECT COUNT(r) FROM Resena r WHERE (r.guion + r.fotografia + r.bandaSonora + r.actuacion) >= 28")
	long contarPositivas();

	@Query("SELECT COUNT(r) FROM Resena r WHERE (r.guion + r.fotografia + r.bandaSonora + r.actuacion) BETWEEN 20 AND 27")
	long contarNeutras();

	@Query("SELECT COUNT(r) FROM Resena r WHERE (r.guion + r.fotografia + r.bandaSonora + r.actuacion) < 20")
	long contarNegativas();
}
