package com.asistenteclinico.security;

import com.asistenteclinico.auth.model.Role;
import com.asistenteclinico.auth.model.User;
import com.asistenteclinico.auth.service.JwtService;
import com.asistenteclinico.common.config.TimeConfig;
import com.asistenteclinico.security.config.JwtConfig;
import com.asistenteclinico.security.config.SecurityConfig;
import com.asistenteclinico.security.exception.ApiSecurityExceptionHandler;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = JwtAuthenticationTests.ProtectedEndpoint.class)
@Import({SecurityConfig.class, JwtConfig.class, JwtService.class, TimeConfig.class,
        ApiSecurityExceptionHandler.class, JwtAuthenticationTests.ProtectedEndpoint.class})
@TestPropertySource(properties = "security.jwt.secret=test-secret-that-is-at-least-32-bytes-long")
class JwtAuthenticationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void createsAccessTokenWithFifteenMinuteLifetimeAndUserClaims() throws Exception {
        User user = user(42L, "patient@example.com", Role.PACIENTE);
        String token = jwtService.createAccessToken(user);
        JsonNode claims = claims(token);

        assertEquals("42", claims.get("sub").asText());
        assertEquals("patient@example.com", claims.get("email").asText());
        assertEquals("PACIENTE", claims.get("roles").get(0).asText());
        assertEquals(900, claims.get("exp").asLong() - claims.get("iat").asLong());
    }

    @Test
    void returns401WhenProtectedEndpointHasNoBearerToken() throws Exception {
        mockMvc.perform(get("/api/v1/admin/security-probe"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void returns403WhenPatientBearerTokenCallsAdminEndpoint() throws Exception {
        String token = jwtService.createAccessToken(user(10L, "patient@example.com", Role.PACIENTE));

        mockMvc.perform(get("/api/v1/admin/security-probe")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void allowsReceptionistBearerTokenOnAdminEndpoint() throws Exception {
        String token = jwtService.createAccessToken(user(11L, "reception@example.com", Role.RECEPCIONISTA));

        mockMvc.perform(get("/api/v1/admin/security-probe")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void returns401WhenBearerTokenSignatureIsInvalid() throws Exception {
        String token = jwtService.createAccessToken(user(12L, "patient@example.com", Role.PACIENTE));
        String[] parts = token.split("\\.");
        String invalidToken = parts[0] + "." + parts[1] + "." + Base64.getUrlEncoder()
                .withoutPadding().encodeToString("invalid-signature".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(get("/api/v1/admin/security-probe")
                        .header("Authorization", "Bearer " + invalidToken))
                .andExpect(status().isUnauthorized());
    }

    private JsonNode claims(String token) throws Exception {
        String encodedClaims = token.split("\\.")[1];
        byte[] decodedClaims = Base64.getUrlDecoder().decode(encodedClaims);
        return objectMapper.readTree(new String(decodedClaims, StandardCharsets.UTF_8));
    }

    private static User user(Long id, String email, Role role) throws Exception {
        User user = new User(email, "encoded-password", role);
        Field idField = User.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(user, id);
        assertTrue(user.getId() > 0);
        return user;
    }

    @org.springframework.web.bind.annotation.RestController
    static class ProtectedEndpoint {
        @org.springframework.web.bind.annotation.GetMapping("/api/v1/admin/security-probe")
        String probe() {
            return "ok";
        }
    }
}
