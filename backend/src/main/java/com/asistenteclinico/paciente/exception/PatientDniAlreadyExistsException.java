package com.asistenteclinico.paciente.exception;

public class PatientDniAlreadyExistsException extends RuntimeException {

    public PatientDniAlreadyExistsException() {
        super("El DNI ya está registrado");
    }
}
