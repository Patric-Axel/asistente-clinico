package com.asistenteclinico.auth.controller;

import com.asistenteclinico.auth.dto.AuthenticatedUserResponse;
import com.asistenteclinico.auth.dto.LoginResponse;
import com.asistenteclinico.auth.dto.RefreshResponse;
import com.asistenteclinico.auth.dto.RegisterResponse;
import com.asistenteclinico.auth.model.Role;
import com.asistenteclinico.auth.model.User;
import com.asistenteclinico.auth.service.AuthService;
import com.asistenteclinico.auth.service.JwtService;
import com.asistenteclinico.auth.exception.EmailAlreadyExistsException;
import com.asistenteclinico.auth.exception.InvalidCredentialsException;
import com.asistenteclinico.paciente.exception.PatientDniAlreadyExistsException;
import com.asistenteclinico.auth.exception.RefreshTokenInvalidException;
import com.asistenteclinico.common.config.TimeConfig;
import com.asistenteclinico.security.config.JwtConfig;
import com.asistenteclinico.security.config.SecurityConfig;
import com.asistenteclinico.security.exception.ApiSecurityExceptionHandler;
import com.asistenteclinico.auth.exception.AuthExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.lang.reflect.Field;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@Import({SecurityConfig.class, JwtConfig.class, JwtService.class, TimeConfig.class,
        ApiSecurityExceptionHandler.class, AuthExceptionHandler.class})
@TestPropertySource(properties = "security.jwt.secret=test-secret-that-is-at-least-32-bytes-long")
class AuthControllerTests {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;
    @MockitoBean
    private AuthService authService;

    @Test
    void registerReturnsCreatedPatientAccount() throws Exception {
        when(authService.register("patient@example.com", "12345678", "Ana", "Paz",
                "+51987654321", "Clave123*"))
                .thenReturn(new RegisterResponse(1L, "patient@example.com", Role.PACIENTE));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"patient@example.com\",\"dni\":\"12345678\","
                                + "\"first_name\":\"Ana\",\"last_name\":\"Paz\","
                                + "\"phone\":\"+51987654321\",\"password\":\"Clave123*\","
                                + "\"confirm_password\":\"Clave123*\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user_id").value(1))
                .andExpect(jsonPath("$.email").value("patient@example.com"))
                .andExpect(jsonPath("$.role").value("PACIENTE"));
        verify(authService).register("patient@example.com", "12345678", "Ana", "Paz",
                "+51987654321", "Clave123*");
    }

    @Test
    void registerRejectsMismatchedPasswordConfirmation() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"patient@example.com\",\"dni\":\"12345678\","
                                + "\"first_name\":\"Ana\",\"last_name\":\"Paz\","
                                + "\"phone\":\"+51987654321\",\"password\":\"Clave123*\","
                                + "\"confirm_password\":\"OtraClave123*\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    void registerRejectsDniThatIsNotEightDigits() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"patient@example.com\",\"dni\":\"1234\","
                                + "\"first_name\":\"Ana\",\"last_name\":\"Paz\","
                                + "\"phone\":\"+51987654321\",\"password\":\"Clave123*\","
                                + "\"confirm_password\":\"Clave123*\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    void registerRejectsInvalidEmailAndShortPassword() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\",\"password\":\"short\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.error.details").isArray());
    }

    @Test
    void registerMapsExistingEmailToConflict() throws Exception {
        when(authService.register("patient@example.com", "12345678", "Ana", "Paz",
                "+51987654321", "Clave123*"))
                .thenThrow(new EmailAlreadyExistsException());

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"patient@example.com\",\"dni\":\"12345678\","
                                + "\"first_name\":\"Ana\",\"last_name\":\"Paz\","
                                + "\"phone\":\"+51987654321\",\"password\":\"Clave123*\","
                                + "\"confirm_password\":\"Clave123*\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("EMAIL_ALREADY_EXISTS"));
    }

    @Test
    void registerMapsExistingDniToConflict() throws Exception {
        when(authService.register("patient@example.com", "12345678", "Ana", "Paz",
                "+51987654321", "Clave123*"))
                .thenThrow(new PatientDniAlreadyExistsException());

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"patient@example.com\",\"dni\":\"12345678\","
                                + "\"first_name\":\"Ana\",\"last_name\":\"Paz\","
                                + "\"phone\":\"+51987654321\",\"password\":\"Clave123*\","
                                + "\"confirm_password\":\"Clave123*\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("DNI_ALREADY_EXISTS"));
    }

    @Test
    void loginReturnsAccessAndRefreshTokensUsingContractFields() throws Exception {
        when(authService.login("patient@example.com", "Clave123*"))
                .thenReturn(new LoginResponse("access-jwt", "refresh-secret", "Bearer", 900,
                        new AuthenticatedUserResponse(1L, "patient@example.com", Role.PACIENTE)));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"patient@example.com\",\"password\":\"Clave123*\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").value("access-jwt"))
                .andExpect(jsonPath("$.refresh_token").value("refresh-secret"))
                .andExpect(jsonPath("$.token_type").value("Bearer"))
                .andExpect(jsonPath("$.expires_in").value(900))
                .andExpect(jsonPath("$.user.id").value(1))
                .andExpect(jsonPath("$.user.role").value("PACIENTE"));
    }

    @Test
    void loginMapsInvalidCredentialsToUnauthorized() throws Exception {
        when(authService.login("patient@example.com", "wrong-password"))
                .thenThrow(new InvalidCredentialsException());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"patient@example.com\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void refreshReturnsNewAccessToken() throws Exception {
        when(authService.refresh("refresh-secret"))
                .thenReturn(new RefreshResponse("new-access-jwt", "Bearer", 900));

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refresh_token\":\"refresh-secret\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").value("new-access-jwt"))
                .andExpect(jsonPath("$.token_type").value("Bearer"))
                .andExpect(jsonPath("$.expires_in").value(900));
    }

    @Test
    void refreshMapsInvalidRefreshTokenToUnauthorized() throws Exception {
        when(authService.refresh("bad-token")).thenThrow(new RefreshTokenInvalidException());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refresh_token\":\"bad-token\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("REFRESH_TOKEN_INVALID"));
    }

    @Test
    void logoutRequiresAccessJwtAndRefreshToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refresh_token\":\"refresh-secret\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHENTICATED"));

        String accessToken = jwtService.createAccessToken(user(71L));
        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refresh_token\":\"refresh-secret\"}"))
                .andExpect(status().isNoContent());

        verify(authService).logout("refresh-secret", 71L);
    }

    @Test
    void logoutMapsRefreshTokenOwnedByAnotherUserToUnauthorized() throws Exception {
        doThrow(new RefreshTokenInvalidException()).when(authService).logout("other-users-refresh", 72L);
        String accessToken = jwtService.createAccessToken(user(72L));

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refresh_token\":\"other-users-refresh\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("REFRESH_TOKEN_INVALID"));
    }

    private static User user(Long id) throws Exception {
        User user = new User("patient@example.com", "bcrypt-hash", Role.PACIENTE);
        Field idField = User.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(user, id);
        return user;
    }
}
