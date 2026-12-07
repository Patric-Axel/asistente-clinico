package com.asistenteclinico.assistant.service;

import com.asistenteclinico.assistant.dto.AssistantResponse;
import com.asistenteclinico.assistant.dto.ChatMessageRequest;
import com.asistenteclinico.assistant.foundry.config.AzureAIProperties;
import com.asistenteclinico.assistant.tools.AssistantToolExecutor;
import com.asistenteclinico.appointment.dto.AvailabilityResponse;
import com.openai.client.OpenAIClient;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseFunctionToolCall;
import com.openai.models.responses.ResponseOutputItem;
import com.openai.models.responses.ResponseCreateParams;
import com.openai.services.blocking.ResponseService;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AssistantServiceTests {

    @Test
    void executesModelToolCallWithAuthenticatedUserAndSendsToolOutputForFollowUp() {
        AzureAIProperties properties = new AzureAIProperties();
        properties.setModel("gpt-4.1-mini");
        OpenAIClient client = mock(OpenAIClient.class);
        ResponseService responseService = mock(ResponseService.class);
        Response toolCallResponse = mock(Response.class);
        Response finalResponse = mock(Response.class);
        AssistantToolExecutor toolExecutor = mock(AssistantToolExecutor.class);
        when(client.responses()).thenReturn(responseService);
        when(responseService.create(org.mockito.ArgumentMatchers.any(ResponseCreateParams.class)))
                .thenReturn(toolCallResponse, finalResponse);
        when(toolCallResponse.output()).thenReturn(List.of(ResponseOutputItem.ofFunctionCall(
                ResponseFunctionToolCall.builder()
                        .callId("call-doctors-1")
                        .name("listar_doctores")
                        .arguments("{}")
                        .build())));
        when(finalResponse.output()).thenReturn(List.of());
        when(toolExecutor.execute("listar_doctores", "{}", 42L)).thenReturn("doctors-result");
        AssistantService service = new AssistantService(properties, JsonMapper.builder().build(), toolExecutor, client);

        AssistantResponse result = service.reply(List.of(new ChatMessageRequest("user", "Lista doctores")), 42L);

        assertEquals("", result.response());
        verify(toolExecutor).execute("listar_doctores", "{}", 42L);
        verify(responseService, times(2)).create(org.mockito.ArgumentMatchers.any(ResponseCreateParams.class));
    }

    @Test
    void dispatchesAvailabilityToolCallWithAuthenticatedUserAndContinuesConversation() {
        AzureAIProperties properties = new AzureAIProperties();
        properties.setModel("gpt-4.1-mini");
        OpenAIClient client = mock(OpenAIClient.class);
        ResponseService responseService = mock(ResponseService.class);
        Response toolCallResponse = mock(Response.class);
        Response finalResponse = mock(Response.class);
        AssistantToolExecutor toolExecutor = mock(AssistantToolExecutor.class);
        when(client.responses()).thenReturn(responseService);
        when(responseService.create(org.mockito.ArgumentMatchers.any(ResponseCreateParams.class)))
                .thenReturn(toolCallResponse, finalResponse);
        when(toolCallResponse.output()).thenReturn(List.of(ResponseOutputItem.ofFunctionCall(
                ResponseFunctionToolCall.builder()
                        .callId("call-availability-1")
                        .name("consultar_disponibilidad")
                        .arguments("{\"doctor_id\":7,\"date\":\"2026-12-07\"}")
                        .build())));
        when(finalResponse.output()).thenReturn(List.of());
        when(toolExecutor.execute("consultar_disponibilidad", "{\"doctor_id\":7,\"date\":\"2026-12-07\"}", 42L))
                .thenReturn(new AvailabilityResponse(7L, LocalDate.of(2026, 12, 7), List.of(LocalTime.of(8, 0))));
        AssistantService service = new AssistantService(properties, JsonMapper.builder().build(), toolExecutor, client);

        service.reply(List.of(new ChatMessageRequest("user", "¿Qué horarios hay el lunes?")), 42L);

        verify(toolExecutor).execute("consultar_disponibilidad",
                "{\"doctor_id\":7,\"date\":\"2026-12-07\"}", 42L);
        verify(responseService, times(2)).create(org.mockito.ArgumentMatchers.any(ResponseCreateParams.class));
    }
}
