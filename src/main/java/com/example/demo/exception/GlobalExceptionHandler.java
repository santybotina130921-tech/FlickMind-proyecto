package com.example.demo.exception;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	private ResponseEntity<Map<String, String>> error(HttpStatus status, String mensaje) {
		return new ResponseEntity<>(Map.of("error", mensaje), status);
	}

	@ExceptionHandler(ApiException.class)
	public ResponseEntity<Map<String, String>> handleApi(ApiException e) {
		return error(e.getStatus(), e.getMessage());
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException e) {
		return error(HttpStatus.BAD_REQUEST, e.getMessage());
	}

	@ExceptionHandler(ClassCastException.class)
	public ResponseEntity<Map<String, String>> handleClassCast(ClassCastException e) {
		return error(HttpStatus.BAD_REQUEST, "Tipo de dato invalido en el JSON");
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, String>> handleJson(HttpMessageNotReadableException e) {
		return error(HttpStatus.BAD_REQUEST, "El cuerpo de la peticion no es un JSON valido");
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Map<String, String>> handleIntegridad(DataIntegrityViolationException e) {
		return error(HttpStatus.CONFLICT, "La operacion viola una restriccion de la base de datos (duplicado o referencia invalida)");
	}

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ResponseEntity<Map<String, String>> handleTamano(MaxUploadSizeExceededException e) {
		return error(HttpStatus.PAYLOAD_TOO_LARGE, "El archivo supera el tamano maximo permitido (5 MB)");
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, String>> handleGeneral(Exception e) {
		log.error("Error no controlado", e);
		return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
	}
}
