package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "sala_miembros")
public class SalaMiembro {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "sala_id", nullable = false)
	private Integer salaId;

	@Column(name = "usuario_id", nullable = false)
	private Integer usuarioId;

	@Column(name = "unido_en", nullable = false)
	private LocalDateTime unidoEn = LocalDateTime.now();

	public SalaMiembro() {
	}

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }

	public Integer getSalaId() { return salaId; }
	public void setSalaId(Integer salaId) { this.salaId = salaId; }

	public Integer getUsuarioId() { return usuarioId; }
	public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }

	public LocalDateTime getUnidoEn() { return unidoEn; }
	public void setUnidoEn(LocalDateTime unidoEn) { this.unidoEn = unidoEn; }

}
