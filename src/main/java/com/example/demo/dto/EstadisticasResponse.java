package com.example.demo.dto;

import java.util.List;

public record EstadisticasResponse(
		long resenasSemana,
		Double valoracionMedia,
		long salasActivas,
		int nivelUsuario,
		List<ItemConteo> masAnalizadas,
		Balance balance,
		List<ItemConteo> generosPopulares) {

	public record ItemConteo(String etiqueta, long total, int porcentaje) {
	}

	public record Balance(long positivas, long neutras, long negativas, int porcentajePositivas) {
	}
}
