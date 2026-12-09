package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "mensajes_sala")
public class MensajeSala {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "sala_id", nullable = false)
	private Integer salaId;

	@Column(name = "usuario_id", nullable = false)
	private Integer usuarioId;

	@Column(nullable = false, length = 500)
	private String contenido;

	@Column(name = "enviado_en", nullable = false)
	private LocalDateTime enviadoEn = LocalDateTime.now();

	public MensajeSala() {
	}

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }

	public Integer getSalaId() { return salaId; }
	public void setSalaId(Integer salaId) { this.salaId = salaId; }

	public Integer getUsuarioId() { return usuarioId; }
	public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }

	public String getContenido() { return contenido; }
	public void setContenido(String contenido) { this.contenido = contenido; }

	public LocalDateTime getEnviadoEn() { return enviadoEn; }
	public void setEnviadoEn(LocalDateTime enviadoEn) { this.enviadoEn = enviadoEn; }

}
