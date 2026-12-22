package com.shitly.shit.Dto;

public record AuthResponse(String accessToken, String tokenType, long expiresIn) {
}
