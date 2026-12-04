package com.asistenteclinico.doctor.controller;

import com.asistenteclinico.common.config.TimeConfig;
import com.asistenteclinico.doctor.dto.DoctorResponse;
import com.asistenteclinico.doctor.exception.DoctorExceptionHandler;
import com.asistenteclinico.doctor.exception.InvalidDoctorScheduleException;
import com.asistenteclinico.auth.exception.AuthExceptionHandler;
import com.asistenteclinico.doctor.model.Doctor;
import com.asistenteclinico.doctor.model.DoctorSchedule;
import com.asistenteclinico.doctor.service.DoctorService;
import com.asistenteclinico.security.config.JwtConfig;
import com.asistenteclinico.security.config.SecurityConfig;
import com.asistenteclinico.security.exception.ApiSecurityExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = DoctorController.class)
@Import({SecurityConfig.class, JwtConfig.class, TimeConfig.class,
        ApiSecurityExceptionHandler.class, DoctorExceptionHandler.class, AuthExceptionHandler.class})
@TestPropertySource(properties = "security.jwt.secret=test-secret-that-is-at-least-32-bytes-long")
class DoctorControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DoctorService doctorService;

    @Test
    @WithMockUser(roles = "RECEPCIONISTA")
    void receptionistCanRegisterDoctorAndReceivesScheduleAndSpecialty() throws Exception {
        Doctor doctor = doctor("Carlos", true, 1L);
        when(doctorService.registerDoctor(any(Doctor.class), any())).thenReturn(doctor);

        mockMvc.perform(post("/api/v1/admin/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"first_name":"Carlos","last_name":"Mendoza","specialty":"Cardiologia",
                                 "schedules":[{"day_of_week":"MONDAY","start_time":"08:00","end_time":"13:00"}]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.specialty").value("Cardiologia"))
                .andExpect(jsonPath("$.schedules[0].day_of_week").value("MONDAY"))
                .andExpect(jsonPath("$.schedules[0].start_time").value("08:00"));
    }

    @Test
    @WithMockUser(roles = "RECEPCIONISTA")
    void invalidScheduleUsesStandardValidationErrorResponse() throws Exception {
        when(doctorService.registerDoctor(any(Doctor.class), any()))
                .thenThrow(new InvalidDoctorScheduleException("No se permiten días repetidos."));

        mockMvc.perform(post("/api/v1/admin/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"first_name":"Carlos","last_name":"Mendoza","specialty":"Cardiologia",
                                 "schedules":[{"day_of_week":"MONDAY","start_time":"08:00","end_time":"13:00"}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.error.details[0].field").value("schedules"));
    }

    @Test
    @WithMockUser(roles = "PACIENTE")
    void patientCannotRegisterDoctor() throws Exception {
        mockMvc.perform(post("/api/v1/admin/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("ACCESS_DENIED"));
    }

    @Test
    @WithMockUser(roles = "PACIENTE")
    void patientDoctorListReturnsOnlyActiveDoctors() throws Exception {
        when(doctorService.findActiveDoctors()).thenReturn(List.of(doctor("Carlos", true, 1L)));

        mockMvc.perform(get("/api/v1/doctors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.doctors.length()").value(1))
                .andExpect(jsonPath("$.doctors[0].active").value(true))
                .andExpect(jsonPath("$.doctors[0].specialty").value("Cardiologia"));
        verify(doctorService).findActiveDoctors();
        verify(doctorService, never()).findAllDoctors();
    }

    @Test
    @WithMockUser(roles = "RECEPCIONISTA")
    void receptionistCannotUsePatientDoctorList() throws Exception {
        mockMvc.perform(get("/api/v1/doctors"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("ACCESS_DENIED"));
    }

    @Test
    @WithMockUser(roles = "RECEPCIONISTA")
    void adminDoctorListReturnsPagedDoctors() throws Exception {
        when(doctorService.findAllDoctors()).thenReturn(List.of(doctor("Carlos", true, 1L)));

        mockMvc.perform(get("/api/v1/admin/doctors?page=0&size=20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.total_elements").value(1));
    }

    private Doctor doctor(String firstName, boolean active, Long scheduleId) {
        Doctor doctor = new Doctor(firstName, "Mendoza", "Cardiologia");
        DoctorSchedule schedule = new DoctorSchedule(DayOfWeek.MONDAY,
                LocalTime.of(8, 0), LocalTime.of(13, 0));
        doctor.addSchedule(schedule);
        return doctor;
    }
}
