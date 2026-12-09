package com.example.demo.dto;

import java.time.LocalDateTime;

public record HistorialItem(String peliculaId, String titulo, String posterUrl, int progresoSeg, LocalDateTime vistoEn) {
}
