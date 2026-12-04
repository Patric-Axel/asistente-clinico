package com.asistenteclinico.assistant.tools;

import com.asistenteclinico.doctor.controller.DoctorController;
import com.asistenteclinico.doctor.dto.DoctorResponse;
import com.asistenteclinico.doctor.model.Doctor;
import com.asistenteclinico.doctor.model.DoctorSchedule;
import com.asistenteclinico.doctor.service.DoctorService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AssistantToolExecutor {

    private final DoctorService doctorService;
    private final ObjectMapper objectMapper;

    public AssistantToolExecutor(DoctorService doctorService, ObjectMapper objectMapper) {
        this.doctorService = doctorService;
        this.objectMapper = objectMapper;
    }

    public Object execute(String toolName, String argumentsJson, Long authenticatedUserId) {
        return switch (toolName) {
            case "listar_doctores" -> listActiveDoctors(argumentsJson);
            default -> throw new IllegalArgumentException("Unsupported assistant tool: " + toolName);
        };
    }

    private DoctorController.DoctorsResponse listActiveDoctors(String argumentsJson) {
        JsonNode arguments = parseArguments(argumentsJson);
        if (!arguments.isObject() || !arguments.isEmpty()) {
            throw new IllegalArgumentException("listar_doctores does not accept arguments");
        }

        List<DoctorResponse> doctors = doctorService.findActiveDoctors().stream()
                .map(this::toResponse)
                .toList();
        return new DoctorController.DoctorsResponse(doctors);
    }

    private JsonNode parseArguments(String argumentsJson) {
        try {
            return objectMapper.readTree(argumentsJson);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Assistant tool arguments must be valid JSON", exception);
        }
    }

    private DoctorResponse toResponse(Doctor doctor) {
        List<DoctorResponse.ScheduleResponse> schedules = doctor.getSchedules().stream()
                .map(this::toScheduleResponse)
                .toList();
        return new DoctorResponse(doctor.getId(), doctor.getFirstName(), doctor.getLastName(),
                doctor.getSpecialty(), doctor.isActive(), schedules, doctor.getCreatedAt());
    }

    private DoctorResponse.ScheduleResponse toScheduleResponse(DoctorSchedule schedule) {
        return new DoctorResponse.ScheduleResponse(schedule.getId(), schedule.getDayOfWeek(),
                schedule.getStartTime(), schedule.getEndTime(), schedule.getConsultationDuration(),
                schedule.getSlotInterval(), schedule.isActive());
    }
}
