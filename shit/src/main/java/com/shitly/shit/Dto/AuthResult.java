package com.shitly.shit.Dto;

public record AuthResult(String accessToken, String refreshToken, long expiresIn) {
}
