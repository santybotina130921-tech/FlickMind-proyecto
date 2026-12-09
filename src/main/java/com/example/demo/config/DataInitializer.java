package com.example.demo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.security.PasswordService;

/**
 * Crea el usuario administrador la primera vez, tomando ADMIN_EMAIL y ADMIN_PASSWORD del .env.
 */
@Component
public class DataInitializer implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

	private final UsuarioRepository usuarioRepository;
	private final PasswordService passwordService;
	private final String adminEmail;
	private final String adminPassword;

	public DataInitializer(UsuarioRepository usuarioRepository, PasswordService passwordService,
			@Value("${flickmind.admin.email}") String adminEmail,
			@Value("${flickmind.admin.password:}") String adminPassword) {
		this.usuarioRepository = usuarioRepository;
		this.passwordService = passwordService;
		this.adminEmail = adminEmail;
		this.adminPassword = adminPassword;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (adminPassword == null || adminPassword.isBlank()) {
			log.info("ADMIN_PASSWORD no configurada: no se crea el administrador");
			return;
		}
		if (usuarioRepository.existsByEmail(adminEmail)) {
			return;
		}
		Usuario admin = new Usuario();
		admin.setNombres("Administrador");
		admin.setApellidos("FlickMind");
		admin.setEmail(adminEmail.toLowerCase());
		admin.setContrasena(passwordService.encode(adminPassword));
		admin.setRol("admin");
		usuarioRepository.save(admin);
		log.info("Administrador creado: {}", adminEmail);
	}
}
