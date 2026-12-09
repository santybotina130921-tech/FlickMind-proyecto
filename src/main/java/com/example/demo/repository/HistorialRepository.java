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
public interface HistorialRepository extends JpaRepository<Historial, Integer> {
	Optional<Historial> findByUsuarioIdAndPeliculaId(Integer usuarioId, String peliculaId);

	List<Historial> findTop20ByUsuarioIdOrderByVistoEnDesc(Integer usuarioId);

	long countByUsuarioId(Integer usuarioId);

	@Query("SELECT h.peliculaId, COUNT(h) FROM Historial h GROUP BY h.peliculaId ORDER BY COUNT(h) DESC")
	List<Object[]> masVistas(Pageable pageable);

	@Query("SELECT p.genero, COUNT(h) FROM Historial h, Pelicula p WHERE h.peliculaId = p.id GROUP BY p.genero ORDER BY COUNT(h) DESC")
	List<Object[]> generosPopulares(Pageable pageable);
}
