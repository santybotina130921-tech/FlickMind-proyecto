package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuario_insignias")
public class UsuarioInsignia {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "usuario_id", nullable = false)
	private Integer usuarioId;

	@Column(name = "insignia_id", nullable = false)
	private Integer insigniaId;

	@Column(name = "obtenida_en", nullable = false)
	private LocalDateTime obtenidaEn = LocalDateTime.now();

	public UsuarioInsignia() {
	}

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }

	public Integer getUsuarioId() { return usuarioId; }
	public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }

	public Integer getInsigniaId() { return insigniaId; }
	public void setInsigniaId(Integer insigniaId) { this.insigniaId = insigniaId; }

	public LocalDateTime getObtenidaEn() { return obtenidaEn; }
	public void setObtenidaEn(LocalDateTime obtenidaEn) { this.obtenidaEn = obtenidaEn; }

}
