package com.asistenteclinico.assistant.tools;

import com.asistenteclinico.doctor.controller.DoctorController;
import com.asistenteclinico.doctor.model.Doctor;
import com.asistenteclinico.doctor.model.DoctorSchedule;
import com.asistenteclinico.doctor.service.DoctorService;
import com.asistenteclinico.appointment.dto.AvailabilityResponse;
import com.asistenteclinico.appointment.service.AppointmentService;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalDate;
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
    @Mock
    private AppointmentService appointmentService;

    @Test
    void listDoctorsReturnsActiveDoctorsInToolResponseShape() {
        Doctor doctor = new Doctor("Carlos", "Mendoza", "Cardiologia");
        doctor.addSchedule(new DoctorSchedule(DayOfWeek.MONDAY,
                LocalTime.of(8, 0), LocalTime.of(13, 0)));
        when(doctorService.findActiveDoctors()).thenReturn(List.of(doctor));
        AssistantToolExecutor executor = new AssistantToolExecutor(doctorService, appointmentService, JsonMapper.builder().build());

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
        AssistantToolExecutor executor = new AssistantToolExecutor(doctorService, appointmentService, JsonMapper.builder().build());

        assertThrows(IllegalArgumentException.class,
                () -> executor.execute("listar_doctores", "{\"patient_id\":42}", 42L));
    }

    @Test
    void rejectsUndeclaredToolName() {
        AssistantToolExecutor executor = new AssistantToolExecutor(doctorService, appointmentService, JsonMapper.builder().build());

        assertThrows(IllegalArgumentException.class,
                () -> executor.execute("listar_pacientes", "{}", 42L));
    }

    @Test
    void rejectsMalformedJsonArguments() {
        AssistantToolExecutor executor = new AssistantToolExecutor(doctorService, appointmentService, JsonMapper.builder().build());

        assertThrows(IllegalArgumentException.class,
                () -> executor.execute("listar_doctores", "{invalid}", 42L));
    }

    @Test
    void availabilityToolDelegatesValidatedArgumentsToAppointmentService() {
        LocalDate date = LocalDate.of(2026, 12, 7);
        AvailabilityResponse expected = new AvailabilityResponse(7L, date, List.of(LocalTime.of(8, 0)));
        when(appointmentService.getAvailability(7L, date)).thenReturn(expected);
        AssistantToolExecutor executor = new AssistantToolExecutor(doctorService, appointmentService,
                JsonMapper.builder().build());

        Object result = executor.execute("consultar_disponibilidad",
                "{\"doctor_id\":7,\"date\":\"2026-12-07\"}", 42L);

        assertEquals(expected, result);
        verify(appointmentService).getAvailability(7L, date);
    }

    @Test
    void availabilityToolRejectsUnknownOrInvalidArguments() {
        AssistantToolExecutor executor = new AssistantToolExecutor(doctorService, appointmentService,
                JsonMapper.builder().build());

        assertThrows(IllegalArgumentException.class, () -> executor.execute("consultar_disponibilidad",
                "{\"doctor_id\":7,\"date\":\"2026-12-07\",\"patient_id\":42}", 42L));
        assertThrows(IllegalArgumentException.class, () -> executor.execute("consultar_disponibilidad",
                "{\"doctor_id\":0,\"date\":\"2026-12-07\"}", 42L));
        assertThrows(IllegalArgumentException.class, () -> executor.execute("consultar_disponibilidad",
                "{\"doctor_id\":7,\"date\":\"2026-02-31\"}", 42L));
    }
}
