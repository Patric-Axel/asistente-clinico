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

    public record ApiErrorResponse(boolean success, ErrorBody error) {
    }

    public record ErrorBody(String code, String message, List<ErrorDetail> details) {
    }

    public record ErrorDetail(String field, String message) {
    }
}
