package com.example.demo.dto;


public record LoginResponse(String challengeToken, String mensaje, int expiraEnSegundos) {
}
