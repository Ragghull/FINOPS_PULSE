package com.dto;

public record RecommendationDto(
        int id,
        String resource_name,
        String team_name,
        String reason,
        String status
) {
}
