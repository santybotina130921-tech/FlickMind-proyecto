package com.example.demo.dto;

import java.util.List;

public record PerfilResponse(UsuarioResumen usuario, String perfilActivo, boolean pinConfigurado, boolean permitePg13, int xpParaSiguienteNivel, List<InsigniaEstado> insignias) {
}
