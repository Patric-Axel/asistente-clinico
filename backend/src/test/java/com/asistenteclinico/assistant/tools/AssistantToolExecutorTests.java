package com.asistenteclinico.assistant.tools;

import com.asistenteclinico.doctor.controller.DoctorController;
import com.asistenteclinico.doctor.model.Doctor;
import com.asistenteclinico.doctor.model.DoctorSchedule;
import com.asistenteclinico.doctor.service.DoctorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssistantToolExecutorTests {

    @Mock
    private DoctorService doctorService;

    @Test
    void listDoctorsReturnsActiveDoctorsInToolResponseShape() {
        Doctor doctor = new Doctor("Carlos", "Mendoza", "Cardiologia");
        doctor.addSchedule(new DoctorSchedule(DayOfWeek.MONDAY,
                LocalTime.of(8, 0), LocalTime.of(13, 0)));
        when(doctorService.findActiveDoctors()).thenReturn(List.of(doctor));
        AssistantToolExecutor executor = new AssistantToolExecutor(doctorService, new ObjectMapper());

        DoctorController.DoctorsResponse response = (DoctorController.DoctorsResponse)
                executor.execute("listar_doctores", "{}", 42L);

        assertEquals(1, response.doctors().size());
        assertEquals("Carlos", response.doctors().getFirst().firstName());
        assertEquals("Cardiologia", response.doctors().getFirst().specialty());
        assertEquals(DayOfWeek.MONDAY, response.doctors().getFirst().schedules().getFirst().dayOfWeek());
        verify(doctorService).findActiveDoctors();
    }

    @Test
    void listDoctorsRejectsUnexpectedArguments() {
        AssistantToolExecutor executor = new AssistantToolExecutor(doctorService, new ObjectMapper());

        assertThrows(IllegalArgumentException.class,
                () -> executor.execute("listar_doctores", "{\"patient_id\":42}", 42L));
    }

    @Test
    void rejectsUndeclaredToolName() {
        AssistantToolExecutor executor = new AssistantToolExecutor(doctorService, new ObjectMapper());

        assertThrows(IllegalArgumentException.class,
                () -> executor.execute("listar_pacientes", "{}", 42L));
    }
}
