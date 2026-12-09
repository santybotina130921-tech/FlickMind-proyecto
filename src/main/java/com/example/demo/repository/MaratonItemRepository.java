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
public interface MaratonItemRepository extends JpaRepository<MaratonItem, Integer> {
	List<MaratonItem> findByMaratonIdOrderByOrdenAsc(Integer maratonId);

	Optional<MaratonItem> findByMaratonIdAndPeliculaId(Integer maratonId, String peliculaId);

	void deleteByMaratonId(Integer maratonId);
}
