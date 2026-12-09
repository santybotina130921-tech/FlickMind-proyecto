package com.example.demo.dto;

import com.example.demo.model.Pelicula;

public record Recomendacion(Pelicula pelicula, int afinidad) {
}
