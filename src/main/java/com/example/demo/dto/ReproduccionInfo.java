package com.example.demo.dto;

import java.util.List;

public record ReproduccionInfo(String peliculaId, String titulo, List<Calidad> calidades, boolean subtitulos) {
}
