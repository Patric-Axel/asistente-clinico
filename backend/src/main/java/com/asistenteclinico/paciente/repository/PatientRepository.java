package com.asistenteclinico.paciente.repository;

import com.asistenteclinico.paciente.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    boolean existsByDni(String dni);
}
