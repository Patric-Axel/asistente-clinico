package com.asistenteclinico.doctor.service;

import com.asistenteclinico.doctor.exception.InvalidDoctorScheduleException;
import com.asistenteclinico.doctor.model.Doctor;
import com.asistenteclinico.doctor.model.DoctorSchedule;
import com.asistenteclinico.doctor.repository.DoctorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DoctorServiceTests {

    @Mock
    private DoctorRepository doctorRepository;

    @InjectMocks
    private DoctorService doctorService;

    @Test
    void registersDoctorWithSchedulesAndPersistsIt() {
        Doctor doctor = new Doctor("Carlos", "Mendoza", "Cardiologia");
        List<DoctorSchedule> schedules = List.of(
                new DoctorSchedule(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(13, 0)),
                new DoctorSchedule(DayOfWeek.WEDNESDAY, LocalTime.of(9, 0), LocalTime.of(18, 0)));
        when(doctorRepository.save(doctor)).thenReturn(doctor);

        doctorService.registerDoctor(doctor, schedules);

        ArgumentCaptor<Doctor> captor = ArgumentCaptor.forClass(Doctor.class);
        verify(doctorRepository).save(captor.capture());
        assertEquals(2, captor.getValue().getSchedules().size());
        assertEquals("Cardiologia", captor.getValue().getSpecialty());
    }

    @Test
    void rejectsRepeatedDaysWithoutPersisting() {
        Doctor doctor = new Doctor("Carlos", "Mendoza", "Cardiologia");
        List<DoctorSchedule> schedules = List.of(
                new DoctorSchedule(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(13, 0)),
                new DoctorSchedule(DayOfWeek.MONDAY, LocalTime.of(14, 0), LocalTime.of(18, 0)));

        assertThrows(InvalidDoctorScheduleException.class,
                () -> doctorService.registerDoctor(doctor, schedules));
        verify(doctorRepository, never()).save(doctor);
    }

    @Test
    void rejectsSchedulesOutsideClinicHoursOrWithInvalidRange() {
        assertInvalidSchedule(LocalTime.of(7, 59), LocalTime.of(12, 0));
        assertInvalidSchedule(LocalTime.of(8, 0), LocalTime.of(18, 1));
        assertInvalidSchedule(LocalTime.of(12, 0), LocalTime.of(12, 0));
        assertInvalidSchedule(LocalTime.of(13, 0), LocalTime.of(12, 0));
    }

    private void assertInvalidSchedule(LocalTime start, LocalTime end) {
        Doctor doctor = new Doctor("Carlos", "Mendoza", "Cardiologia");
        List<DoctorSchedule> schedules = List.of(new DoctorSchedule(DayOfWeek.MONDAY, start, end));
        assertThrows(InvalidDoctorScheduleException.class,
                () -> doctorService.registerDoctor(doctor, schedules));
        verify(doctorRepository, never()).save(doctor);
    }
}
