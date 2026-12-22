package com.shitly.shit.Dto;

import java.time.LocalDateTime;

public record ActivityResponse(LocalDateTime clickDate, Long clickCount) {
}
