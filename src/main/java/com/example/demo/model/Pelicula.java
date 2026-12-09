package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "peliculas")
public class Pelicula {

	@Id
	@Column(length = 36)
	private String id;

	@Column(nullable = false, length = 150)
	private String titulo;

	@Column(nullable = false, length = 50)
	private String genero;

	@Column(nullable = false, length = 10)
	private String tipo = "PELICULA";

	@Column(nullable = false)
	private int anio;

	@Column(nullable = false, length = 10)
	private String clasificacion;

	@Column(nullable = false)
	private double rating;

	@Column(length = 100)
	private String director;

	@Column(length = 255)
	private String reparto;

	@Column(columnDefinition = "TEXT")
	private String sinopsis;

	@Column(name = "poster_url", length = 255)
	private String posterUrl;

	@Column(name = "duracion_min")
	private Integer duracionMin;

	@Column(name = "video_url", length = 255)
	private String videoUrl;

	@Column(name = "imdb_id", length = 20)
	private String imdbId;

	public Pelicula() {
	}

	public String getId() { return id; }
	public void setId(String id) { this.id = id; }

	public String getTitulo() { return titulo; }
	public void setTitulo(String titulo) { this.titulo = titulo; }

	public String getGenero() { return genero; }
	public void setGenero(String genero) { this.genero = genero; }

	public String getTipo() { return tipo; }
	public void setTipo(String tipo) { this.tipo = tipo; }

	public int getAnio() { return anio; }
	public void setAnio(int anio) { this.anio = anio; }

	public String getClasificacion() { return clasificacion; }
	public void setClasificacion(String clasificacion) { this.clasificacion = clasificacion; }

	public double getRating() { return rating; }
	public void setRating(double rating) { this.rating = rating; }

	public String getDirector() { return director; }
	public void setDirector(String director) { this.director = director; }

	public String getReparto() { return reparto; }
	public void setReparto(String reparto) { this.reparto = reparto; }

	public String getSinopsis() { return sinopsis; }
	public void setSinopsis(String sinopsis) { this.sinopsis = sinopsis; }

	public String getPosterUrl() { return posterUrl; }
	public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

	public Integer getDuracionMin() { return duracionMin; }
	public void setDuracionMin(Integer duracionMin) { this.duracionMin = duracionMin; }

	public String getVideoUrl() { return videoUrl; }
	public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }

	public String getImdbId() { return imdbId; }
	public void setImdbId(String imdbId) { this.imdbId = imdbId; }

	public static String nuevoId() { return java.util.UUID.randomUUID().toString(); }

}
