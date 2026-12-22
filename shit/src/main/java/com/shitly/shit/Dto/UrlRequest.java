package com.shitly.shit.Dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonAlias;

public record UrlRequest(
        @JsonAlias("originalUrl") String url,
        LocalDateTime expiresAt) {
}