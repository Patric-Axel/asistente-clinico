package com.asistenteclinico.appointment.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AppointmentExceptionHandler {

    @ExceptionHandler(InvalidAppointmentRequestException.class)
    ResponseEntity<ApiErrorResponse> handleInvalidAppointmentRequest(InvalidAppointmentRequestException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiErrorResponse(
                false, new ErrorBody("VALIDATION_ERROR", exception.getMessage())));
    }

    public record ApiErrorResponse(boolean success, ErrorBody error) {
    }

    public record ErrorBody(String code, String message) {
    }
}
