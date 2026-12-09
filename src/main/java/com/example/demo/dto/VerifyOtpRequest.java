package com.example.demo.dto;


public record VerifyOtpRequest(String challengeToken, String codigo) {
}
