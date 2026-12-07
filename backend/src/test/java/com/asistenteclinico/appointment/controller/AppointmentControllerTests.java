package com.asistenteclinico.appointment.controller;

import com.asistenteclinico.appointment.dto.AvailabilityResponse;
import com.asistenteclinico.appointment.exception.AppointmentExceptionHandler;
import com.asistenteclinico.appointment.service.AppointmentService;
import com.asistenteclinico.doctor.exception.DoctorExceptionHandler;
import com.asistenteclinico.security.config.JwtConfig;
import com.asistenteclinico.security.config.SecurityConfig;
import com.asistenteclinico.security.exception.ApiSecurityExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AppointmentController.class)
@Import({SecurityConfig.class, JwtConfig.class, ApiSecurityExceptionHandler.class,
        AppointmentExceptionHandler.class, DoctorExceptionHandler.class})
@TestPropertySource(properties = "security.jwt.secret=test-secret-that-is-at-least-32-bytes-long")
class AppointmentControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppointmentService appointmentService;

    @Test
    void patientCanQueryAvailabilityWithContractQueryParameterNames() throws Exception {
        LocalDate date = LocalDate.of(2026, 12, 7);
        when(appointmentService.getAvailability(7L, date))
                .thenReturn(new AvailabilityResponse(7L, date, List.of(LocalTime.of(8, 0), LocalTime.of(10, 0))));

        mockMvc.perform(get("/api/v1/appointments/availability?doctor_id=7&date=2026-12-07")
                        .with(jwt().jwt(token -> token.subject("42"))
                                .authorities(new SimpleGrantedAuthority("ROLE_PACIENTE"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.doctor_id").value(7))
                .andExpect(jsonPath("$.date").value("2026-12-07"))
                .andExpect(jsonPath("$.available_slots[0]").value("08:00"))
                .andExpect(jsonPath("$.available_slots[1]").value("10:00"));

        verify(appointmentService).getAvailability(7L, date);
    }

    @Test
    @WithMockUser(roles = "RECEPCIONISTA")
    void receptionistCannotQueryPatientAvailabilityEndpoint() throws Exception {
        mockMvc.perform(get("/api/v1/appointments/availability?doctor_id=7&date=2026-12-07"))
                .andExpect(status().isForbidden());

        verify(appointmentService, never()).getAvailability(7L, LocalDate.of(2026, 12, 7));
    }
}
