package com.asistenteclinico.assistant.tools;

import com.asistenteclinico.appointment.dto.AvailabilityResponse;
import com.asistenteclinico.appointment.service.AppointmentService;
import com.asistenteclinico.doctor.controller.DoctorController;
import com.asistenteclinico.doctor.dto.DoctorResponse;
import com.asistenteclinico.doctor.model.Doctor;
import com.asistenteclinico.doctor.model.DoctorSchedule;
import com.asistenteclinico.doctor.service.DoctorService;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Component
public class AssistantToolExecutor {

    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final ObjectMapper objectMapper;

    public AssistantToolExecutor(DoctorService doctorService, AppointmentService appointmentService,
                                 ObjectMapper objectMapper) {
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
        this.objectMapper = objectMapper;
    }

    public Object execute(String toolName, String argumentsJson, Long authenticatedUserId) {
        return switch (toolName) {
            case "listar_doctores" -> listActiveDoctors(argumentsJson);
            case "consultar_disponibilidad" -> getAvailability(argumentsJson);
            default -> throw new IllegalArgumentException("Unsupported assistant tool: " + toolName);
        };
    }

    private AvailabilityResponse getAvailability(String argumentsJson) {
        JsonNode arguments = parseArguments(argumentsJson);
        JsonNode doctorId = arguments.path("doctor_id");
        JsonNode date = arguments.path("date");
        if (!arguments.isObject() || arguments.size() != 2 || !doctorId.isIntegralNumber()
                || doctorId.longValue() < 1 || !date.isTextual()) {
            throw new IllegalArgumentException("consultar_disponibilidad requires doctor_id and date");
        }
        try {
            return appointmentService.getAvailability(doctorId.longValue(), LocalDate.parse(date.asString()));
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("consultar_disponibilidad date must be a valid ISO date", exception);
        }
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
        } catch (JacksonException exception) {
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
