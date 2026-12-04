package com.asistenteclinico.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LogoutRequest(@NotBlank(message = "Es obligatorio.") String refreshToken) {
}
