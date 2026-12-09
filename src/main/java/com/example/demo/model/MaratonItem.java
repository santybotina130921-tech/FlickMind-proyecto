package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "maraton_items")
public class MaratonItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "maraton_id", nullable = false)
	private Integer maratonId;

	@Column(name = "pelicula_id", nullable = false, length = 36)
	private String peliculaId;

	@Column(nullable = false)
	private Integer orden = 1;

	@Column(nullable = false)
	private Boolean visto = false;

	public MaratonItem() {
	}

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }

	public Integer getMaratonId() { return maratonId; }
	public void setMaratonId(Integer maratonId) { this.maratonId = maratonId; }

	public String getPeliculaId() { return peliculaId; }
	public void setPeliculaId(String peliculaId) { this.peliculaId = peliculaId; }

	public Integer getOrden() { return orden; }
	public void setOrden(Integer orden) { this.orden = orden; }

	public Boolean getVisto() { return visto; }
	public void setVisto(Boolean visto) { this.visto = visto; }

}
