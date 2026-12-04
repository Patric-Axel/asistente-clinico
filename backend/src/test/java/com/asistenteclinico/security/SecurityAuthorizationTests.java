package com.asistenteclinico.security;

import com.asistenteclinico.security.config.SecurityConfig;
import com.asistenteclinico.security.config.JwtConfig;
import com.asistenteclinico.security.exception.ApiSecurityExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SecurityAuthorizationTests.ProtectedEndpoint.class)
@Import({SecurityConfig.class, JwtConfig.class, ApiSecurityExceptionHandler.class,
        SecurityAuthorizationTests.ProtectedEndpoint.class})
@TestPropertySource(properties = "security.jwt.secret=test-secret-that-is-at-least-32-bytes-long")
class SecurityAuthorizationTests {

    @Autowired
    private MockMvc mockMvc;


    @Test
    void returns401WhenAdminEndpointHasNoAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/admin/security-probe"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "PACIENTE")
    void returns403WhenPatientAccessesAdminEndpoint() throws Exception {
        mockMvc.perform(get("/api/v1/admin/security-probe"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "RECEPCIONISTA")
    void allowsReceptionistToAccessAdminEndpoint() throws Exception {
        mockMvc.perform(get("/api/v1/admin/security-probe"))
                .andExpect(status().isOk());
    }

    @org.springframework.web.bind.annotation.RestController
    static class ProtectedEndpoint {
        @org.springframework.web.bind.annotation.GetMapping("/api/v1/admin/security-probe")
        String probe() {
            return "ok";
        }
    }
}
