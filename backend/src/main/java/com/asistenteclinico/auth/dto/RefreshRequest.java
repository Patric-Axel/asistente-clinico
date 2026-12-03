package com.asistenteclinico.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(@NotBlank(message = "Es obligatorio.") String refreshToken) {
}
