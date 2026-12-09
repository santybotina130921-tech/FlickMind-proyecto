package com.example.demo.dto;


public record TokenResponse(String token, String tipo, int expiraEnMinutos, String perfil, UsuarioResumen usuario) {
}
