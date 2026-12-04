package com.asistenteclinico.doctor.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public record DoctorResponse(
        Long id,
        String firstName,
        String lastName,
        String specialty,
        Boolean active,
        List<ScheduleResponse> schedules,
        LocalDateTime createdAt) {

    public record ScheduleResponse(
            Long id,
            DayOfWeek dayOfWeek,
            @JsonFormat(pattern = "HH:mm") LocalTime startTime,
            @JsonFormat(pattern = "HH:mm") LocalTime endTime,
            int consultationDuration,
            int slotInterval,
            boolean active) {
    }
}
