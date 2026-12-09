package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "resenas_locacion")
public class ResenaLocacion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "locacion_id", nullable = false)
	private Integer locacionId;

	@Column(name = "usuario_id", nullable = false)
	private Integer usuarioId;

	@Column(nullable = false)
	private Integer calificacion;

	@Column(columnDefinition = "TEXT")
	private String comentario;

	@Column(name = "foto_url", length = 255)
	private String fotoUrl;

	@Column(name = "audio_url", length = 255)
	private String audioUrl;

	@Column(columnDefinition = "TEXT")
	private String transcripcion;

	@Column(name = "creado_en", nullable = false)
	private LocalDateTime creadoEn = LocalDateTime.now();

	public ResenaLocacion() {
	}

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }

	public Integer getLocacionId() { return locacionId; }
	public void setLocacionId(Integer locacionId) { this.locacionId = locacionId; }

	public Integer getUsuarioId() { return usuarioId; }
	public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }

	public Integer getCalificacion() { return calificacion; }
	public void setCalificacion(Integer calificacion) { this.calificacion = calificacion; }

	public String getComentario() { return comentario; }
	public void setComentario(String comentario) { this.comentario = comentario; }

	public String getFotoUrl() { return fotoUrl; }
	public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }

	public String getAudioUrl() { return audioUrl; }
	public void setAudioUrl(String audioUrl) { this.audioUrl = audioUrl; }

	public String getTranscripcion() { return transcripcion; }
	public void setTranscripcion(String transcripcion) { this.transcripcion = transcripcion; }

	public LocalDateTime getCreadoEn() { return creadoEn; }
	public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }

}
