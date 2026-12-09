package com.example.demo.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.demo.exception.ApiException;
import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.security.PasswordService;

@Service
public class UsuarioService {

	private final UsuarioRepository usuarioRepository;
	private final PasswordService passwordService;

	public UsuarioService(UsuarioRepository usuarioRepository, PasswordService passwordService) {
		this.usuarioRepository = usuarioRepository;
		this.passwordService = passwordService;
	}

	public List<Usuario> findAll() {
		return usuarioRepository.findAll();
	}

	public List<Usuario> findByNombre(String nombre) {
		return usuarioRepository.findByNombresContainingIgnoreCaseOrApellidosContainingIgnoreCase(nombre, nombre);
	}

	public Usuario findById(Integer id) {
		return usuarioRepository.findById(id).orElse(null);
	}

	private void validar(Usuario u, boolean exigirContrasena) {
		if (u.getNombres() == null || u.getNombres().isBlank() || u.getApellidos() == null || u.getApellidos().isBlank()) {
			throw new IllegalArgumentException("nombres y apellidos son obligatorios");
		}
		if (u.getEmail() == null || !u.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
			throw new IllegalArgumentException("El correo no es valido");
		}
		if (exigirContrasena && (u.getContrasena() == null || u.getContrasena().length() < 8)) {
			throw new IllegalArgumentException("La contrasena debe tener al menos 8 caracteres");
		}
		if (u.getRol() == null || !(u.getRol().equals("cliente") || u.getRol().equals("admin"))) {
			throw new IllegalArgumentException("rol invalido (cliente o admin)");
		}
	}

	public Usuario create(Usuario u) {
		validar(u, true);
		u.setId(null);
		u.setEmail(u.getEmail().trim().toLowerCase());
		if (usuarioRepository.existsByEmail(u.getEmail())) {
			throw new ApiException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo");
		}
		u.setContrasena(passwordService.encode(u.getContrasena()));
		return usuarioRepository.save(u);
	}

	public Usuario update(Integer id, Usuario nuevo) {
		Usuario actual = usuarioRepository.findById(id).orElse(null);
		if (actual == null) {
			return null;
		}
		validar(nuevo, false);
		actual.setNombres(nuevo.getNombres());
		actual.setApellidos(nuevo.getApellidos());
		actual.setEmail(nuevo.getEmail().trim().toLowerCase());
		actual.setRol(nuevo.getRol());
		if (nuevo.getActivo() != null) {
			actual.setActivo(nuevo.getActivo());
		}
		if (nuevo.getContrasena() != null && !nuevo.getContrasena().isBlank()) {
			if (nuevo.getContrasena().length() < 8) {
				throw new IllegalArgumentException("La contrasena debe tener al menos 8 caracteres");
			}
			actual.setContrasena(passwordService.encode(nuevo.getContrasena()));
		}
		return usuarioRepository.save(actual);
	}

	public Usuario patch(Integer id, Map<String, Object> updates) {
		Usuario u = usuarioRepository.findById(id).orElse(null);
		if (u == null) {
			return null;
		}
		updates.forEach((key, value) -> {
			switch (key) {
			case "nombres":
				u.setNombres((String) value);
				break;
			case "apellidos":
				u.setApellidos((String) value);
				break;
			case "email":
				u.setEmail(((String) value).trim().toLowerCase());
				break;
			case "rol":
				u.setRol((String) value);
				break;
			case "activo":
				u.setActivo((Boolean) value);
				break;
			case "contrasena":
				String nueva = (String) value;
				if (nueva == null || nueva.length() < 8) {
					throw new IllegalArgumentException("La contrasena debe tener al menos 8 caracteres");
				}
				u.setContrasena(passwordService.encode(nueva));
				break;
			default:
				break;
			}
		});
		validar(u, false);
		return usuarioRepository.save(u);
	}

	public void deleteById(Integer id) {
		usuarioRepository.deleteById(id);
	}
}
