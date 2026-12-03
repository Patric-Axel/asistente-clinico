package com.asistenteclinico.auth.dto;

public record RefreshResponse(String accessToken, String tokenType, long expiresIn) {
}
