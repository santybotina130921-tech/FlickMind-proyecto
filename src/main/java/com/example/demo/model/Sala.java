package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "salas")
public class Sala {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(nullable = false, unique = true, length = 8)
	private String codigo;

	@Column(nullable = false, length = 100)
	private String nombre;

	@Column(name = "anfitrion_id", nullable = false)
	private Integer anfitrionId;

	@Column(name = "pelicula_id", nullable = false, length = 36)
	private String peliculaId;

	@Column(name = "maraton_id")
	private Integer maratonId;

	@Column(nullable = false, length = 10)
	private String estado = "ABIERTA";

	@Column(name = "posicion_seg", nullable = false)
	private Integer posicionSeg = 0;

	@Column(nullable = false)
	private Boolean reproduciendo = false;

	@Column(name = "creado_en", nullable = false)
	private LocalDateTime creadoEn = LocalDateTime.now();

	public Sala() {
	}

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }

	public String getCodigo() { return codigo; }
	public void setCodigo(String codigo) { this.codigo = codigo; }

	public String getNombre() { return nombre; }
	public void setNombre(String nombre) { this.nombre = nombre; }

	public Integer getAnfitrionId() { return anfitrionId; }
	public void setAnfitrionId(Integer anfitrionId) { this.anfitrionId = anfitrionId; }

	public String getPeliculaId() { return peliculaId; }
	public void setPeliculaId(String peliculaId) { this.peliculaId = peliculaId; }

	public Integer getMaratonId() { return maratonId; }
	public void setMaratonId(Integer maratonId) { this.maratonId = maratonId; }

	public String getEstado() { return estado; }
	public void setEstado(String estado) { this.estado = estado; }

	public Integer getPosicionSeg() { return posicionSeg; }
	public void setPosicionSeg(Integer posicionSeg) { this.posicionSeg = posicionSeg; }

	public Boolean getReproduciendo() { return reproduciendo; }
	public void setReproduciendo(Boolean reproduciendo) { this.reproduciendo = reproduciendo; }

	public LocalDateTime getCreadoEn() { return creadoEn; }
	public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }

}
