package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "consentimientos_cookies")
public class ConsentimientoCookies {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "visitante_id", nullable = false, length = 36)
	private String visitanteId;

	@Column(nullable = false)
	private Boolean analiticas = false;

	@Column(nullable = false)
	private Boolean sesion = true;

	@Column(name = "creado_en", nullable = false)
	private LocalDateTime creadoEn = LocalDateTime.now();

	public ConsentimientoCookies() {
	}

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }

	public String getVisitanteId() { return visitanteId; }
	public void setVisitanteId(String visitanteId) { this.visitanteId = visitanteId; }

	public Boolean getAnaliticas() { return analiticas; }
	public void setAnaliticas(Boolean analiticas) { this.analiticas = analiticas; }

	public Boolean getSesion() { return sesion; }
	public void setSesion(Boolean sesion) { this.sesion = sesion; }

	public LocalDateTime getCreadoEn() { return creadoEn; }
	public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }

}
