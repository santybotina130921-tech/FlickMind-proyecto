package com.example.demo.dto;

import java.util.List;

public record MoodMatchResponse(List<String> estados, List<Recomendacion> resultados, String nota) {
}
