package com.asistenteclinico.auth.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Es obligatorio.")
        @Email(message = "Debe ser un correo valido.")
        @Size(max = 120, message = "No puede superar 120 caracteres.") String email,
        @NotBlank(message = "Es obligatorio.")
        @Pattern(regexp = "^[0-9]{8}$", message = "Debe tener exactamente 8 digitos.") String dni,
        @NotBlank(message = "Es obligatorio.")
        @Size(max = 80, message = "No puede superar 80 caracteres.") String firstName,
        @NotBlank(message = "Es obligatorio.")
        @Size(max = 80, message = "No puede superar 80 caracteres.") String lastName,
        @NotBlank(message = "Es obligatorio.")
        @Pattern(regexp = "^(?=.*[0-9])[0-9+() -]{7,20}$", message = "Debe ser un numero de celular valido.")
        String phone,
        @NotBlank(message = "Es obligatorio.")
        @Size(min = 8, max = 72, message = "Debe tener entre 8 y 72 caracteres.") String password,
        @NotBlank(message = "Es obligatorio.") String confirmPassword) {

    @AssertTrue(message = "La confirmacion debe coincidir con la contrasena.")
    public boolean isPasswordConfirmationValid() {
        return password != null && password.equals(confirmPassword);
    }
}
