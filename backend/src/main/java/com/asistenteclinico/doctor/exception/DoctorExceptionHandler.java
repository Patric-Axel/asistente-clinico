package com.asistenteclinico.doctor.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class DoctorExceptionHandler {

    @ExceptionHandler(InvalidDoctorScheduleException.class)
    ResponseEntity<ApiErrorResponse> handleInvalidSchedule(InvalidDoctorScheduleException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiErrorResponse(
                false,
                new ErrorBody("VALIDATION_ERROR", "Los datos enviados no son válidos.",
                        List.of(new ErrorDetail("schedules", exception.getMessage())))));
    }

    @ExceptionHandler(DoctorNotFoundException.class)
    ResponseEntity<ApiErrorResponse> handleDoctorNotFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorResponse(
                false, new ErrorBody("DOCTOR_NOT_FOUND", "El doctor no existe.")));
    }

    @ExceptionHandler(DoctorInactiveException.class)
    ResponseEntity<ApiErrorResponse> handleDoctorInactive() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErrorResponse(
                false, new ErrorBody("DOCTOR_INACTIVE", "El doctor está inactivo.")));
    }

    public record ApiErrorResponse(boolean success, ErrorBody error) {
    }

    public record ErrorBody(String code, String message, List<ErrorDetail> details) {
        public ErrorBody(String code, String message) {
            this(code, message, List.of());
        }
    }

    public record ErrorDetail(String field, String message) {
    }
}
