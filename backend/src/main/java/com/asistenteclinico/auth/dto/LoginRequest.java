package com.asistenteclinico.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Es obligatorio.")
        @Email(message = "Debe ser un correo válido.")
        @Size(max = 120, message = "No puede superar 120 caracteres.") String email,
        @NotBlank(message = "Es obligatorio.")
        @Size(max = 72, message = "No puede superar 72 caracteres.") String password) {
}
