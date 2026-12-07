package com.asistenteclinico.appointment.service;

import com.asistenteclinico.appointment.dto.AvailabilityResponse;
import com.asistenteclinico.appointment.exception.InvalidAppointmentRequestException;
import com.asistenteclinico.appointment.repository.AppointmentRepository;
import com.asistenteclinico.doctor.exception.DoctorInactiveException;
import com.asistenteclinico.doctor.exception.DoctorNotFoundException;
import com.asistenteclinico.doctor.model.Doctor;
import com.asistenteclinico.doctor.model.DoctorSchedule;
import com.asistenteclinico.doctor.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AppointmentService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final Clock clock;

    public AppointmentService(DoctorRepository doctorRepository, AppointmentRepository appointmentRepository,
                             Clock clock) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public AvailabilityResponse getAvailability(Long doctorId, LocalDate date) {
        LocalDate today = LocalDate.now(clock);
        if (date == null || date.isBefore(today)) {
            throw new InvalidAppointmentRequestException("La fecha debe ser hoy o una fecha posterior.");
        }

        Doctor doctor = doctorRepository.findById(doctorId).orElseThrow(DoctorNotFoundException::new);
        if (!doctor.isActive()) {
            throw new DoctorInactiveException();
        }

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime startOfNextDay = date.plusDays(1).atStartOfDay();
        LocalDateTime now = LocalDateTime.now(clock);
        Set<LocalDateTime> occupiedSlots = new HashSet<>(appointmentRepository
                .findOccupiedStartAtByDoctorIdAndDate(doctorId, startOfDay, startOfNextDay, now));

        List<LocalTime> availableSlots = doctor.getSchedules().stream()
                .filter(DoctorSchedule::isActive)
                .filter(schedule -> schedule.getDayOfWeek() == date.getDayOfWeek())
                .flatMap(schedule -> buildSlots(schedule).stream())
                .filter(slot -> !date.equals(today) || !slot.isBefore(now.toLocalTime()))
                .filter(slot -> !occupiedSlots.contains(date.atTime(slot)))
                .toList();

        return new AvailabilityResponse(doctorId, date, availableSlots);
    }

    private List<LocalTime> buildSlots(DoctorSchedule schedule) {
        java.util.ArrayList<LocalTime> slots = new java.util.ArrayList<>();
        LocalTime slot = schedule.getStartTime();
        while (!slot.plusMinutes(schedule.getConsultationDuration()).isAfter(schedule.getEndTime())) {
            slots.add(slot);
            slot = slot.plusMinutes(schedule.getSlotInterval());
        }
        return slots;
    }
}
