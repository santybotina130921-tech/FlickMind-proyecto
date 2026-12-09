package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "maratones")
public class Maraton {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "usuario_id", nullable = false)
	private Integer usuarioId;

	@Column(nullable = false, length = 100)
	private String nombre;

	@Column(length = 255)
	private String descripcion;

	@Column(nullable = false)
	private Boolean publica = false;

	@Column(name = "creado_en", nullable = false)
	private LocalDateTime creadoEn = LocalDateTime.now();

	public Maraton() {
	}

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }

	public Integer getUsuarioId() { return usuarioId; }
	public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }

	public String getNombre() { return nombre; }
	public void setNombre(String nombre) { this.nombre = nombre; }

	public String getDescripcion() { return descripcion; }
	public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

	public Boolean getPublica() { return publica; }
	public void setPublica(Boolean publica) { this.publica = publica; }

	public LocalDateTime getCreadoEn() { return creadoEn; }
	public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }

}
