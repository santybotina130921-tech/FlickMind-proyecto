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
public interface SalaRepository extends JpaRepository<Sala, Integer> {
	Optional<Sala> findByCodigo(String codigo);

	List<Sala> findByEstadoOrderByCreadoEnDesc(String estado);

	long countByEstado(String estado);

	long countByAnfitrionId(Integer anfitrionId);
}
