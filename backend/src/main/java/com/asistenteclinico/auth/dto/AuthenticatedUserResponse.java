package com.asistenteclinico.auth.dto;

import com.asistenteclinico.auth.model.Role;

public record AuthenticatedUserResponse(Long id, String email, Role role) {
}
