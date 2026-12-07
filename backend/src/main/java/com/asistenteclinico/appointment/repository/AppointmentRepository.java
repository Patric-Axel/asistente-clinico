package com.asistenteclinico.appointment.repository;

import com.asistenteclinico.appointment.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @Query("""
            select appointment.startAt from Appointment appointment
            where appointment.doctor.id = :doctorId
              and appointment.startAt >= :startOfDay
              and appointment.startAt < :startOfNextDay
              and (appointment.status = com.asistenteclinico.appointment.model.AppointmentStatus.CONFIRMADA
                   or (appointment.status = com.asistenteclinico.appointment.model.AppointmentStatus.RESERVADA
                       and appointment.expiresAt > :now))
            """)
    List<LocalDateTime> findOccupiedStartAtByDoctorIdAndDate(
            @Param("doctorId") Long doctorId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("startOfNextDay") LocalDateTime startOfNextDay,
            @Param("now") LocalDateTime now);
}
