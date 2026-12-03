package com.asistenteclinico.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Es obligatorio.")
        @Email(message = "Debe ser un correo válido.")
        @Size(max = 120, message = "No puede superar 120 caracteres.") String email,
        @NotBlank(message = "Es obligatorio.")
        @Size(min = 8, max = 72, message = "Debe tener entre 8 y 72 caracteres.") String password) {
}
