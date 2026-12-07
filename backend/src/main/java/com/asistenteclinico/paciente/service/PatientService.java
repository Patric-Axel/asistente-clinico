package com.asistenteclinico.paciente.service;

import com.asistenteclinico.auth.model.User;
import com.asistenteclinico.paciente.exception.PatientDniAlreadyExistsException;
import com.asistenteclinico.paciente.model.Patient;
import com.asistenteclinico.paciente.repository.PatientRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public boolean dniExists(String dni) {
        return patientRepository.existsByDni(dni);
    }

    @Transactional
    public void createProfile(User user, String dni, String firstName, String lastName, String phone) {
        if (patientRepository.existsByDni(dni)) {
            throw new PatientDniAlreadyExistsException();
        }
        try {
            patientRepository.save(new Patient(user, dni, firstName, lastName, phone));
        } catch (DataIntegrityViolationException exception) {
            if (violatesDniConstraint(exception)) {
                throw new PatientDniAlreadyExistsException();
            }
            throw exception;
        }
    }

    private static boolean violatesDniConstraint(DataIntegrityViolationException exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof ConstraintViolationException violation
                    && "uk_patients_dni".equalsIgnoreCase(violation.getConstraintName())) {
                return true;
            }
            if (cause.getMessage() != null && cause.getMessage().contains("uk_patients_dni")) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }
}
