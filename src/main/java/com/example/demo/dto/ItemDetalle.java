package com.example.demo.dto;

import com.example.demo.model.Pelicula;

public record ItemDetalle(Integer itemId, Integer orden, Boolean visto, Pelicula pelicula) {
}
