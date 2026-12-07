package com.asistenteclinico.appointment.service;

import com.asistenteclinico.appointment.dto.AvailabilityResponse;
import com.asistenteclinico.appointment.exception.InvalidAppointmentRequestException;
import com.asistenteclinico.appointment.repository.AppointmentRepository;
import com.asistenteclinico.doctor.exception.DoctorInactiveException;
import com.asistenteclinico.doctor.exception.DoctorNotFoundException;
import com.asistenteclinico.doctor.model.Doctor;
import com.asistenteclinico.doctor.model.DoctorSchedule;
import com.asistenteclinico.doctor.repository.DoctorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTests {

    private static final Long DOCTOR_ID = 7L;
    private static final ZoneId LIMA = ZoneId.of("America/Lima");

    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private AppointmentRepository appointmentRepository;

    private AppointmentService appointmentService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(LocalDateTime.of(2026, 12, 1, 7, 30).atZone(LIMA).toInstant(), LIMA);
        appointmentService = new AppointmentService(doctorRepository, appointmentRepository, clock);
    }

    @Test
    void returnsOnlyScheduleSlotsThatAreNotOccupied() {
        LocalDate date = LocalDate.of(2026, 12, 7); // Monday
        givenActiveDoctorWithSchedule(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(13, 0));
        when(appointmentRepository.findOccupiedStartAtByDoctorIdAndDate(
                DOCTOR_ID, date.atStartOfDay(), date.plusDays(1).atStartOfDay(), LocalDateTime.of(2026, 12, 1, 7, 30)))
                .thenReturn(List.of(LocalDateTime.of(2026, 12, 7, 9, 0)));

        AvailabilityResponse response = appointmentService.getAvailability(DOCTOR_ID, date);

        assertEquals(DOCTOR_ID, response.doctorId());
        assertEquals(date, response.date());
        assertEquals(List.of(LocalTime.of(8, 0), LocalTime.of(10, 0), LocalTime.of(11, 0), LocalTime.of(12, 0)),
                response.availableSlots());
    }

    @Test
    void omitsSlotsThatHaveAlreadyPassedToday() {
        LocalDate today = LocalDate.of(2026, 12, 1);
        appointmentService = new AppointmentService(doctorRepository, appointmentRepository,
                Clock.fixed(LocalDateTime.of(2026, 12, 1, 9, 30).atZone(LIMA).toInstant(), LIMA));
        givenActiveDoctorWithSchedule(DayOfWeek.TUESDAY, LocalTime.of(8, 0), LocalTime.of(13, 0));
        when(appointmentRepository.findOccupiedStartAtByDoctorIdAndDate(
                DOCTOR_ID, today.atStartOfDay(), today.plusDays(1).atStartOfDay(), LocalDateTime.of(2026, 12, 1, 9, 30)))
                .thenReturn(List.of());

        AvailabilityResponse response = appointmentService.getAvailability(DOCTOR_ID, today);

        assertEquals(List.of(LocalTime.of(10, 0), LocalTime.of(11, 0), LocalTime.of(12, 0)),
                response.availableSlots());
    }

    @Test
    void rejectsPastDates() {
        assertThrows(InvalidAppointmentRequestException.class,
                () -> appointmentService.getAvailability(DOCTOR_ID, LocalDate.of(2026, 11, 30)));
    }

    @Test
    void rejectsUnknownDoctor() {
        when(doctorRepository.findById(DOCTOR_ID)).thenReturn(Optional.empty());

        assertThrows(DoctorNotFoundException.class,
                () -> appointmentService.getAvailability(DOCTOR_ID, LocalDate.of(2026, 12, 7)));
    }

    @Test
    void rejectsInactiveDoctor() {
        Doctor doctor = mock(Doctor.class);
        when(doctorRepository.findById(DOCTOR_ID)).thenReturn(Optional.of(doctor));
        when(doctor.isActive()).thenReturn(false);

        assertThrows(DoctorInactiveException.class,
                () -> appointmentService.getAvailability(DOCTOR_ID, LocalDate.of(2026, 12, 7)));
    }

    private void givenActiveDoctorWithSchedule(DayOfWeek day, LocalTime start, LocalTime end) {
        Doctor doctor = mock(Doctor.class);
        DoctorSchedule schedule = mock(DoctorSchedule.class);
        when(doctorRepository.findById(DOCTOR_ID)).thenReturn(Optional.of(doctor));
        when(doctor.isActive()).thenReturn(true);
        when(doctor.getSchedules()).thenReturn(List.of(schedule));
        when(schedule.isActive()).thenReturn(true);
        when(schedule.getDayOfWeek()).thenReturn(day);
        when(schedule.getStartTime()).thenReturn(start);
        when(schedule.getEndTime()).thenReturn(end);
        when(schedule.getConsultationDuration()).thenReturn(45);
        when(schedule.getSlotInterval()).thenReturn(60);
    }
}
