package com.asistenteclinico.paciente.service;

import com.asistenteclinico.auth.model.Role;
import com.asistenteclinico.auth.model.User;
import com.asistenteclinico.paciente.exception.PatientDniAlreadyExistsException;
import com.asistenteclinico.paciente.model.Patient;
import com.asistenteclinico.paciente.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientServiceTests {

    @Mock
    private PatientRepository patientRepository;

    @Test
    void createsPatientProfileForExistingAccount() {
        PatientService patientService = new PatientService(patientRepository);
        User account = new User("patient@example.com", "bcrypt-hash", Role.PACIENTE);
        when(patientRepository.existsByDni("12345678")).thenReturn(false);

        patientService.createProfile(account, "12345678", "Ana", "Paz", "+51987654321");

        ArgumentCaptor<Patient> patientCaptor = ArgumentCaptor.forClass(Patient.class);
        verify(patientRepository).save(patientCaptor.capture());
        Patient patient = patientCaptor.getValue();
        assertEquals(account, patient.getUser());
        assertEquals("12345678", patient.getDni());
        assertEquals("Ana", patient.getFirstName());
        assertEquals("Paz", patient.getLastName());
        assertEquals("+51987654321", patient.getPhone());
    }

    @Test
    void rejectsDuplicateDniBeforePersistingProfile() {
        PatientService patientService = new PatientService(patientRepository);
        User account = new User("patient@example.com", "bcrypt-hash", Role.PACIENTE);
        when(patientRepository.existsByDni("12345678")).thenReturn(true);

        assertThrows(PatientDniAlreadyExistsException.class,
                () -> patientService.createProfile(account, "12345678", "Ana", "Paz", "+51987654321"));

        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void mapsConcurrentUniqueDniViolationToPatientConflict() {
        PatientService patientService = new PatientService(patientRepository);
        User account = new User("patient@example.com", "bcrypt-hash", Role.PACIENTE);
        when(patientRepository.existsByDni("12345678")).thenReturn(false);
        when(patientRepository.save(any(Patient.class)))
                .thenThrow(new DataIntegrityViolationException("uk_patients_dni"));

        assertThrows(PatientDniAlreadyExistsException.class,
                () -> patientService.createProfile(account, "12345678", "Ana", "Paz", "+51987654321"));
    }
}
