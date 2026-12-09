package com.example.demo.dto;


public record ResenaRequest(String peliculaId, Integer guion, Integer fotografia, Integer bandaSonora, Integer actuacion, String comentario, String transcripcion, Integer audioSegundos) {
}
