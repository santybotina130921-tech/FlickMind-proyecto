package com.example.demo.security;

import org.springframework.http.HttpStatus;

import com.example.demo.exception.ApiException;

import jakarta.servlet.http.HttpServletRequest;

public record Sesion(Integer usuarioId, String email, String rol, String perfil) {

	public static final String ATRIBUTO = "flickmind.sesion";

	public static Sesion de(HttpServletRequest request) {
		Object s = request.getAttribute(ATRIBUTO);
		if (s == null) {
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesion");
		}
		return (Sesion) s;
	}

	public boolean esAdmin() {
		return "admin".equalsIgnoreCase(rol);
	}

	public boolean esKids() {
		return "KIDS".equalsIgnoreCase(perfil);
	}

	public void exigirAdmin() {
		if (!esAdmin()) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Se requiere rol administrador");
		}
	}

	public void exigirAdulto() {
		if (esKids()) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Accion no permitida en el perfil Kids");
		}
	}
}
