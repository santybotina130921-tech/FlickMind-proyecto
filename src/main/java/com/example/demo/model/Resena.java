package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "resenas")
public class Resena {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "usuario_id", nullable = false)
	private Integer usuarioId;

	@Column(name = "pelicula_id", nullable = false, length = 36)
	private String peliculaId;

	@Column(nullable = false)
	private Integer guion;

	@Column(nullable = false)
	private Integer fotografia;

	@Column(name = "banda_sonora", nullable = false)
	private Integer bandaSonora;

	@Column(nullable = false)
	private Integer actuacion;

	@Column(columnDefinition = "TEXT")
	private String comentario;

	@Column(name = "audio_url", length = 255)
	private String audioUrl;

	@Column(name = "audio_segundos")
	private Integer audioSegundos;

	@Column(columnDefinition = "TEXT")
	private String transcripcion;

	@Column(name = "creado_en", nullable = false)
	private LocalDateTime creadoEn = LocalDateTime.now();

	public Resena() {
	}

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }

	public Integer getUsuarioId() { return usuarioId; }
	public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }

	public String getPeliculaId() { return peliculaId; }
	public void setPeliculaId(String peliculaId) { this.peliculaId = peliculaId; }

	public Integer getGuion() { return guion; }
	public void setGuion(Integer guion) { this.guion = guion; }

	public Integer getFotografia() { return fotografia; }
	public void setFotografia(Integer fotografia) { this.fotografia = fotografia; }

	public Integer getBandaSonora() { return bandaSonora; }
	public void setBandaSonora(Integer bandaSonora) { this.bandaSonora = bandaSonora; }

	public Integer getActuacion() { return actuacion; }
	public void setActuacion(Integer actuacion) { this.actuacion = actuacion; }

	public String getComentario() { return comentario; }
	public void setComentario(String comentario) { this.comentario = comentario; }

	public String getAudioUrl() { return audioUrl; }
	public void setAudioUrl(String audioUrl) { this.audioUrl = audioUrl; }

	public Integer getAudioSegundos() { return audioSegundos; }
	public void setAudioSegundos(Integer audioSegundos) { this.audioSegundos = audioSegundos; }

	public String getTranscripcion() { return transcripcion; }
	public void setTranscripcion(String transcripcion) { this.transcripcion = transcripcion; }

	public LocalDateTime getCreadoEn() { return creadoEn; }
	public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }

	public double getPromedio() { return Math.round(((guion + fotografia + bandaSonora + actuacion) / 4.0) * 10.0) / 10.0; }

}
