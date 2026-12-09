package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "locaciones")
public class Locacion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "pelicula_id", nullable = false, length = 36)
	private String peliculaId;

	@Column(nullable = false, length = 120)
	private String nombre;

	@Column(length = 80)
	private String ciudad;

	@Column(length = 80)
	private String pais;

	@Column(nullable = false)
	private Double latitud;

	@Column(nullable = false)
	private Double longitud;

	@Column(length = 255)
	private String descripcion;

	public Locacion() {
	}

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }

	public String getPeliculaId() { return peliculaId; }
	public void setPeliculaId(String peliculaId) { this.peliculaId = peliculaId; }

	public String getNombre() { return nombre; }
	public void setNombre(String nombre) { this.nombre = nombre; }

	public String getCiudad() { return ciudad; }
	public void setCiudad(String ciudad) { this.ciudad = ciudad; }

	public String getPais() { return pais; }
	public void setPais(String pais) { this.pais = pais; }

	public Double getLatitud() { return latitud; }
	public void setLatitud(Double latitud) { this.latitud = latitud; }

	public Double getLongitud() { return longitud; }
	public void setLongitud(Double longitud) { this.longitud = longitud; }

	public String getDescripcion() { return descripcion; }
	public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

}
