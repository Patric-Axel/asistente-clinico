package com.asistenteclinico.assistant.controller;

import com.asistenteclinico.assistant.dto.AssistantResponse;
import com.asistenteclinico.assistant.dto.ChatMessageRequest;
import com.asistenteclinico.assistant.service.AssistantService;
import com.asistenteclinico.security.config.JwtConfig;
import com.asistenteclinico.security.config.SecurityConfig;
import com.asistenteclinico.security.exception.ApiSecurityExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AssistantController.class)
@Import({SecurityConfig.class, JwtConfig.class, ApiSecurityExceptionHandler.class})
@TestPropertySource(properties = "security.jwt.secret=test-secret-that-is-at-least-32-bytes-long")
class AssistantControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AssistantService assistantService;

    @Test
    void authenticatedPatientSendsRecentMessagesAndReceivesAssistantResponse() throws Exception {
        when(assistantService.reply(anyList(), anyLong()))
                .thenReturn(new AssistantResponse("Respuesta del asistente."));

        mockMvc.perform(post("/api/v1/assistant/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"messages":[
                                  {"role":"user","content":"¿Cuál es mi última cita?"},
                                  {"role":"assistant","content":"Voy a consultar tus citas."},
                                  {"role":"user","content":"¿Y cuándo es?"}
                                ]}
                                """).with(jwt().jwt(token -> token.subject("42"))
                        .authorities(new SimpleGrantedAuthority("ROLE_PACIENTE"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.response").value("Respuesta del asistente."));

        verify(assistantService).reply(List.of(
                new ChatMessageRequest("user", "¿Cuál es mi última cita?"),
                new ChatMessageRequest("assistant", "Voy a consultar tus citas."),
                new ChatMessageRequest("user", "¿Y cuándo es?")), 42L);
    }

    @Test
    void rejectsUnauthenticatedRequest() throws Exception {
        mockMvc.perform(post("/api/v1/assistant/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"messages\":[{\"role\":\"user\",\"content\":\"Hola\"}] }"))
                .andExpect(status().isUnauthorized());

        verify(assistantService, never()).reply(anyList(), anyLong());
    }

    @Test
    @WithMockUser(roles = "PACIENTE")
    void rejectsEmptyMessageList() throws Exception {
        mockMvc.perform(post("/api/v1/assistant/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"messages\":[]}"))
                .andExpect(status().isBadRequest());

        verify(assistantService, never()).reply(anyList(), anyLong());
    }
}
