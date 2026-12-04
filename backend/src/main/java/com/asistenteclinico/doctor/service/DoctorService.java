package com.asistenteclinico.doctor.service;

import com.asistenteclinico.doctor.model.Doctor;
import com.asistenteclinico.doctor.model.DoctorSchedule;
import com.asistenteclinico.doctor.repository.DoctorRepository;
import com.asistenteclinico.doctor.exception.InvalidDoctorScheduleException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.time.DayOfWeek;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class DoctorService {

    private static final LocalTime CLINIC_OPEN = LocalTime.of(8, 0);
    private static final LocalTime CLINIC_CLOSE = LocalTime.of(18, 0);

    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @Transactional
    public Doctor registerDoctor(Doctor doctor, List<DoctorSchedule> schedules) {
        validateSchedules(schedules);
        schedules.forEach(doctor::addSchedule);
        return doctorRepository.save(doctor);
    }

    @Transactional(readOnly = true)
    public List<Doctor> findAllDoctors() {
        return doctorRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Doctor> findActiveDoctors() {
        return doctorRepository.findAllByActiveTrue();
    }

    private void validateSchedules(List<DoctorSchedule> schedules) {
        if (schedules == null || schedules.isEmpty()) {
            throw new InvalidDoctorScheduleException("El doctor debe tener al menos un horario.");
        }

        Set<DayOfWeek> days = new HashSet<>();
        for (DoctorSchedule schedule : schedules) {
            if (schedule.getDayOfWeek() == null || !days.add(schedule.getDayOfWeek())) {
                throw new InvalidDoctorScheduleException("No se permiten días repetidos.");
            }
            LocalTime start = schedule.getStartTime();
            LocalTime end = schedule.getEndTime();
            if (start == null || end == null
                    || start.isBefore(CLINIC_OPEN)
                    || end.isAfter(CLINIC_CLOSE)
                    || !end.isAfter(start)) {
                throw new InvalidDoctorScheduleException("El horario debe estar entre 08:00 y 18:00 y tener un rango válido.");
            }
        }
    }
}
