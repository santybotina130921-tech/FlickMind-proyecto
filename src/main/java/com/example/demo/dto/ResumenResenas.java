package com.example.demo.dto;

import java.util.List;

import com.example.demo.model.Resena;

public record ResumenResenas(String peliculaId, long totalResenas, Double guion, Double fotografia, Double bandaSonora, Double actuacion, Double promedio, List<Resena> resenas) {
}
