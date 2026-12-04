package com.asistenteclinico.auth.dto;

import com.asistenteclinico.auth.model.Role;

public record RegisterResponse(Long userId, String email, Role role) {
}
