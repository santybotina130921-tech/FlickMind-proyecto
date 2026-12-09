package com.example.demo.service;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import com.example.demo.exception.ApiException;
import com.example.demo.model.MensajeSala;
import com.example.demo.model.Sala;
import com.example.demo.dto.SalaEstadoRequest;
import com.example.demo.security.JwtService;
import com.example.demo.security.Sesion;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Sincronizacion en tiempo real de las salas Watch Party.
 * Conexion: ws://localhost:8081/ws/salas?codigo=ABCD2345&token=<JWT>
 * Mensajes del cliente (JSON): {"tipo":"chat","contenido":"hola"} | {"tipo":"play","posicionSeg":120}
 * | {"tipo":"pause","posicionSeg":300} | {"tipo":"seek","posicionSeg":45}  (play/pause/seek solo el anfitrion)
 */
@Component
public class SalaWebSocketHandler extends TextWebSocketHandler {

	private static final Logger log = LoggerFactory.getLogger(SalaWebSocketHandler.class);

	private final JwtService jwtService;
	private final SalaService salaService;
	private final ObjectMapper mapper = new ObjectMapper();
	private final Map<String, Set<WebSocketSession>> salas = new ConcurrentHashMap<>();

	public SalaWebSocketHandler(JwtService jwtService, SalaService salaService) {
		this.jwtService = jwtService;
		this.salaService = salaService;
	}

	@Override
	public void afterConnectionEstablished(WebSocketSession session) throws Exception {
		try {
			Map<String, String> params = UriComponentsBuilder.fromUri(session.getUri()).build().getQueryParams().toSingleValueMap();
			Sesion sesion = jwtService.validar(params.getOrDefault("token", ""));
			Sala sala = salaService.obtenerEntidad(params.get("codigo"));
			if (!salaService.esMiembro(sala, sesion.usuarioId())) {
				session.close(CloseStatus.POLICY_VIOLATION.withReason("Debes unirte a la sala primero"));
				return;
			}
			session.getAttributes().put("sesion", sesion);
			session.getAttributes().put("codigo", sala.getCodigo());
			salas.computeIfAbsent(sala.getCodigo(), k -> ConcurrentHashMap.newKeySet()).add(session);
			enviar(session, Map.of("tipo", "estado", "reproduciendo", sala.getReproduciendo(), "posicionSeg", sala.getPosicionSeg()));
			difundir(sala.getCodigo(), Map.of("tipo", "entra", "usuarioId", sesion.usuarioId()));
		} catch (ApiException e) {
			session.close(CloseStatus.POLICY_VIOLATION.withReason(e.getMessage()));
		}
	}

	@Override
	protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
		Sesion sesion = (Sesion) session.getAttributes().get("sesion");
		String codigo = (String) session.getAttributes().get("codigo");
		if (sesion == null || codigo == null) {
			return;
		}
		try {
			JsonNode n = mapper.readTree(message.getPayload());
			String tipo = n.path("tipo").asText("");
			switch (tipo) {
			case "chat":
				MensajeSala m = salaService.enviarMensaje(codigo, sesion.usuarioId(), n.path("contenido").asText(""));
				difundir(codigo, Map.of("tipo", "chat", "usuarioId", m.getUsuarioId(), "contenido", m.getContenido(),
						"enviadoEn", m.getEnviadoEn().toString()));
				break;
			case "play":
			case "pause":
			case "seek":
				int posicion = n.path("posicionSeg").asInt(0);
				Boolean reproduciendo = tipo.equals("seek") ? null : tipo.equals("play");
				Sala sala = salaService.actualizarEstado(codigo, sesion.usuarioId(), new SalaEstadoRequest(reproduciendo, posicion));
				difundir(codigo, Map.of("tipo", tipo, "posicionSeg", sala.getPosicionSeg()));
				break;
			default:
				enviar(session, Map.of("tipo", "error", "mensaje", "tipo de mensaje desconocido"));
			}
		} catch (ApiException e) {
			enviar(session, Map.of("tipo", "error", "mensaje", e.getMessage()));
		} catch (IOException e) {
			enviar(session, Map.of("tipo", "error", "mensaje", "JSON invalido"));
		}
	}

	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
		String codigo = (String) session.getAttributes().get("codigo");
		if (codigo != null && salas.containsKey(codigo)) {
			salas.get(codigo).remove(session);
		}
	}

	private void difundir(String codigo, Map<String, Object> mensaje) {
		Set<WebSocketSession> sesiones = salas.get(codigo);
		if (sesiones == null) {
			return;
		}
		for (WebSocketSession s : sesiones) {
			enviar(s, mensaje);
		}
	}

	private void enviar(WebSocketSession session, Map<String, Object> mensaje) {
		if (!session.isOpen()) {
			return;
		}
		try {
			String json = mapper.writeValueAsString(mensaje);
			synchronized (session) {
				session.sendMessage(new TextMessage(json));
			}
		} catch (IOException e) {
			log.warn("No se pudo enviar por WebSocket: {}", e.getMessage());
		}
	}
}
