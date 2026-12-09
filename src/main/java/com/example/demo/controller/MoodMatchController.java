package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.MoodMatchRequest;
import com.example.demo.dto.MoodMatchResponse;
import com.example.demo.security.Sesion;
import com.example.demo.service.MoodMatchService;
import com.example.demo.service.PerfilService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/ia")
@Tag(name = "MoodMatch IA", description = "Recomendaciones segun el estado de animo descrito en lenguaje natural")
public class MoodMatchController {

	private final MoodMatchService moodMatchService;
	private final PerfilService perfilService;

	public MoodMatchController(MoodMatchService moodMatchService, PerfilService perfilService) {
		this.moodMatchService = moodMatchService;
		this.perfilService = perfilService;
	}

	@Operation(summary = "Recomendar peliculas por estado de animo", description = "En perfil Kids solo recomienda titulos permitidos.")
	@PostMapping("/moodmatch")
	public ResponseEntity<MoodMatchResponse> moodMatch(@RequestBody MoodMatchRequest body, HttpServletRequest request) {
		Sesion s = Sesion.de(request);
		String descripcion = body == null ? null : body.descripcion();
		return ResponseEntity.ok(moodMatchService.recomendar(descripcion, perfilService.permitidas(s)));
	}
}
