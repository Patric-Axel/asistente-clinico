package com.asistenteclinico.doctor.repository;

import com.asistenteclinico.doctor.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    @Override
    @EntityGraph(attributePaths = "schedules")
    List<Doctor> findAll();

    @EntityGraph(attributePaths = "schedules")
    @Query("select distinct d from Doctor d where d.active = true")
    List<Doctor> findAllByActiveTrue();
}
