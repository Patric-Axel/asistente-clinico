package com.asistenteclinico.auth.exception;

import com.asistenteclinico.paciente.exception.PatientDniAlreadyExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class AuthExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        List<ApiErrorResponse.ErrorDetail> details = exception.getBindingResult().getFieldErrors().stream()
                .map(this::toDetail)
                .toList();
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Los datos enviados no son válidos.", details);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiErrorResponse> handleUnreadableBody() {
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Los datos enviados no son válidos.", List.of());
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    ResponseEntity<ApiErrorResponse> handleDuplicateEmail() {
        return error(HttpStatus.CONFLICT, "EMAIL_ALREADY_EXISTS", "El correo ya está registrado.", List.of());
    }

    @ExceptionHandler(PatientDniAlreadyExistsException.class)
    ResponseEntity<ApiErrorResponse> handleDuplicatePatientDni() {
        return error(HttpStatus.CONFLICT, "DNI_ALREADY_EXISTS", "El DNI ya esta registrado.", List.of());
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    ResponseEntity<ApiErrorResponse> handleInvalidCredentials() {
        return error(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Correo o contraseña incorrectos.", List.of());
    }

    @ExceptionHandler(RefreshTokenInvalidException.class)
    ResponseEntity<ApiErrorResponse> handleInvalidRefreshToken() {
        return error(HttpStatus.UNAUTHORIZED, "REFRESH_TOKEN_INVALID", "El refresh token no es válido.", List.of());
    }

    private ApiErrorResponse.ErrorDetail toDetail(FieldError error) {
        return new ApiErrorResponse.ErrorDetail(error.getField(), error.getDefaultMessage());
    }

    private ResponseEntity<ApiErrorResponse> error(
            HttpStatus status,
            String code,
            String message,
            List<ApiErrorResponse.ErrorDetail> details) {
        return ResponseEntity.status(status).body(new ApiErrorResponse(
                false,
                new ApiErrorResponse.ErrorBody(code, message, details.isEmpty() ? null : details)));
    }

    public record ApiErrorResponse(boolean success, ErrorBody error) {
        public record ErrorBody(String code, String message, List<ErrorDetail> details) {
        }

        public record ErrorDetail(String field, String message) {
        }
    }
}
