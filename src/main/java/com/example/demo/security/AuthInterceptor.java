package com.example.demo.security;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.demo.exception.ApiException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Exige "Authorization: Bearer <JWT>" en las rutas /api/** (arquitectura sin estado, RNF).
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

	private final JwtService jwtService;

	public AuthInterceptor(JwtService jwtService) {
		this.jwtService = jwtService;
	}

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
			return true;
		}
		String header = request.getHeader("Authorization");
		if (header == null || !header.startsWith("Bearer ")) {
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Falta la cabecera Authorization: Bearer <token>");
		}
		Sesion sesion = jwtService.validar(header.substring(7).trim());
		request.setAttribute(Sesion.ATRIBUTO, sesion);
		return true;
	}
}
