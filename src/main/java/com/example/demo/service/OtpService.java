package com.example.demo.service;

import java.security.SecureRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.example.demo.exception.ApiException;

@Service
public class OtpService {

	private static final Logger log = LoggerFactory.getLogger(OtpService.class);

	private final ObjectProvider<JavaMailSender> mailSender;
	private final boolean logEnConsola;
	private final String remitente;
	private final int minutos;
	private final SecureRandom random = new SecureRandom();

	public OtpService(ObjectProvider<JavaMailSender> mailSender,
			@Value("${otp.log-en-consola:true}") boolean logEnConsola,
			@Value("${spring.mail.username:}") String remitente,
			@Value("${otp.expira-minutos:5}") int minutos) {
		this.mailSender = mailSender;
		this.logEnConsola = logEnConsola;
		this.remitente = remitente;
		this.minutos = minutos;
	}

	public String generarCodigo() {
		return String.format("%06d", random.nextInt(1_000_000));
	}

	public void enviar(String email, String codigo) {
		JavaMailSender sender = mailSender.getIfAvailable();
		boolean enviado = false;
		if (sender != null) {
			try {
				SimpleMailMessage m = new SimpleMailMessage();
				if (remitente != null && !remitente.isBlank()) {
					m.setFrom(remitente);
				}
				m.setTo(email);
				m.setSubject("Tu codigo de verificacion de FlickMind");
				m.setText("Tu codigo es: " + codigo + "\nExpira en " + minutos + " minutos.\nSi no fuiste tu, ignora este mensaje.");
				sender.send(m);
				enviado = true;
			} catch (MailException e) {
				log.warn("No se pudo enviar el correo: {}", e.getMessage());
			}
		}
		if (logEnConsola) {
			log.info("[DESARROLLO] OTP para {}: {}", email, codigo);
		} else if (!enviado) {
			throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo enviar el codigo por correo");
		}
	}
}
