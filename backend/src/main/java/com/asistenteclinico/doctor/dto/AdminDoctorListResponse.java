package com.asistenteclinico.doctor.dto;

import java.util.List;

public record AdminDoctorListResponse(
        List<DoctorResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages) {
}
