package com.shitly.shit.Dto;

import java.util.List;

public record UrlAnalyticsResponse(
        Long urlId,
        Long totalClicks,
        List<ActivityResponse> dailyClicks) {
}
