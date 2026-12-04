package com.asistenteclinico.assistant.controller;

import com.asistenteclinico.assistant.dto.AssistantMessagesRequest;
import com.asistenteclinico.assistant.dto.AssistantResponse;
import com.asistenteclinico.assistant.service.AssistantService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/assistant")
public class AssistantController {

    private final AssistantService assistantService;

    public AssistantController(AssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping("/messages")
    public AssistantResponse sendMessages(
            @Valid @RequestBody AssistantMessagesRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return assistantService.reply(request.messages(), Long.valueOf(jwt.getSubject()));
    }
}
