package com.asistenteclinico.assistant.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record AssistantMessagesRequest(
        @NotEmpty List<@Valid ChatMessageRequest> messages) {
}
