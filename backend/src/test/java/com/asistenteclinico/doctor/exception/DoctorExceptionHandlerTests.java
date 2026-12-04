package com.asistenteclinico.doctor.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DoctorExceptionHandlerTests {

    @Test
    void mapsScheduleValidationFailureToStandardBadRequestResponse() {
        DoctorExceptionHandler handler = new DoctorExceptionHandler();

        var response = handler.handleInvalidSchedule(
                new InvalidDoctorScheduleException("No se permiten días repetidos."));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(false, response.getBody().success());
        assertEquals("VALIDATION_ERROR", response.getBody().error().code());
        assertEquals("schedules", response.getBody().error().details().getFirst().field());
    }
}
