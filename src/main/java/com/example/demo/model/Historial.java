package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "historial")
public class Historial {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "usuario_id", nullable = false)
	private Integer usuarioId;

	@Column(name = "pelicula_id", nullable = false, length = 36)
	private String peliculaId;

	@Column(name = "progreso_seg", nullable = false)
	private Integer progresoSeg = 0;

	@Column(name = "visto_en", nullable = false)
	private LocalDateTime vistoEn = LocalDateTime.now();

	public Historial() {
	}

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }

	public Integer getUsuarioId() { return usuarioId; }
	public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }

	public String getPeliculaId() { return peliculaId; }
	public void setPeliculaId(String peliculaId) { this.peliculaId = peliculaId; }

	public Integer getProgresoSeg() { return progresoSeg; }
	public void setProgresoSeg(Integer progresoSeg) { this.progresoSeg = progresoSeg; }

	public LocalDateTime getVistoEn() { return vistoEn; }
	public void setVistoEn(LocalDateTime vistoEn) { this.vistoEn = vistoEn; }

}
