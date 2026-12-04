package com.asistenteclinico.assistant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ChatMessageRequest(
        @NotBlank @Pattern(regexp = "user|assistant") String role,
        @NotBlank String content) {
}
