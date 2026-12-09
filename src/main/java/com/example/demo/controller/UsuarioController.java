package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Usuario;
import com.example.demo.security.Sesion;
import com.example.demo.service.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Administracion de usuarios (solo rol admin)")
public class UsuarioController {

	private final UsuarioService usuarioService;

	public UsuarioController(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}

	private void admin(HttpServletRequest request) {
		Sesion.de(request).exigirAdmin();
	}

	@Operation(summary = "Obtener todos los usuarios")
	@GetMapping
	public ResponseEntity<List<Usuario>> getAllUsuarios(HttpServletRequest request) {
		admin(request);
		return new ResponseEntity<>(usuarioService.findAll(), HttpStatus.OK);
	}

	@Operation(summary = "Buscar usuarios por nombre o apellido")
	@GetMapping("/buscar")
	public ResponseEntity<List<Usuario>> getUsuariosByQuery(@RequestParam String nombre, HttpServletRequest request) {
		admin(request);
		return new ResponseEntity<>(usuarioService.findByNombre(nombre), HttpStatus.OK);
	}

	@Operation(summary = "Informacion del cliente (cabecera User-Agent)")
	@GetMapping("/cabecera")
	public ResponseEntity<String> getAgentInfo(@RequestHeader("User-Agent") String userAgent) {
		return new ResponseEntity<>("Informacion del cliente (User-Agent): " + userAgent, HttpStatus.OK);
	}

	@Operation(summary = "Obtener usuario por ID")
	@GetMapping("/{id}")
	public ResponseEntity<?> getUsuarioById(@PathVariable Integer id, HttpServletRequest request) {
		admin(request);
		Usuario u = usuarioService.findById(id);
		return u != null ? new ResponseEntity<>(u, HttpStatus.OK)
				: new ResponseEntity<>(Map.of("error", "Usuario no encontrado"), HttpStatus.NOT_FOUND);
	}

	@Operation(summary = "Crear usuario (admin)", description = "La contrasena se guarda cifrada con bcrypt.")
	@PostMapping
	public ResponseEntity<Usuario> createUsuario(@RequestBody Usuario usuario, HttpServletRequest request) {
		admin(request);
		return new ResponseEntity<>(usuarioService.create(usuario), HttpStatus.CREATED);
	}

	@Operation(summary = "Actualizar usuario por completo (PUT)")
	@PutMapping("/{id}")
	public ResponseEntity<?> updateUsuario(@PathVariable Integer id, @RequestBody Usuario usuario, HttpServletRequest request) {
		admin(request);
		Usuario u = usuarioService.update(id, usuario);
		return u != null ? new ResponseEntity<>(u, HttpStatus.OK)
				: new ResponseEntity<>(Map.of("error", "Usuario no encontrado"), HttpStatus.NOT_FOUND);
	}

	@Operation(summary = "Actualizacion parcial de usuario (PATCH)")
	@PatchMapping("/{id}")
	public ResponseEntity<?> patchUsuario(@PathVariable Integer id, @RequestBody Map<String, Object> updates, HttpServletRequest request) {
		admin(request);
		Usuario u = usuarioService.patch(id, updates);
		return u != null ? new ResponseEntity<>(u, HttpStatus.OK)
				: new ResponseEntity<>(Map.of("error", "Usuario no encontrado"), HttpStatus.NOT_FOUND);
	}

	@Operation(summary = "Eliminar usuario")
	@DeleteMapping("/{id}")
	public ResponseEntity<?> deleteUsuario(@PathVariable Integer id, HttpServletRequest request) {
		admin(request);
		if (usuarioService.findById(id) == null) {
			return new ResponseEntity<>(Map.of("error", "Usuario no encontrado"), HttpStatus.NOT_FOUND);
		}
		usuarioService.deleteById(id);
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}
}
