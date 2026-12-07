package com.asistenteclinico.auth.service;

import com.asistenteclinico.auth.dto.AuthenticatedUserResponse;
import com.asistenteclinico.auth.dto.LoginResponse;
import com.asistenteclinico.auth.dto.RefreshResponse;
import com.asistenteclinico.auth.dto.RegisterResponse;
import com.asistenteclinico.auth.exception.EmailAlreadyExistsException;
import com.asistenteclinico.auth.exception.InvalidCredentialsException;
import com.asistenteclinico.auth.exception.RefreshTokenInvalidException;
import com.asistenteclinico.auth.model.RefreshToken;
import com.asistenteclinico.auth.model.Role;
import com.asistenteclinico.auth.model.User;
import com.asistenteclinico.paciente.exception.PatientDniAlreadyExistsException;
import com.asistenteclinico.paciente.service.PatientService;
import com.asistenteclinico.auth.repository.RefreshTokenRepository;
import com.asistenteclinico.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HexFormat;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTests {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-12-03T15:00:00Z"), ZoneId.of("America/Lima"));

    @Mock
    private UserRepository userRepository;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private PatientService patientService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, patientService, refreshTokenRepository, passwordEncoder,
                jwtService, CLOCK, Duration.ofDays(30));
    }

    @Test
    void registersPatientWithEncodedPassword() throws Exception {
        User savedUser = user(21L, "patient@example.com", "bcrypt-hash", Role.PACIENTE);
        when(userRepository.existsByEmail("patient@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Clave123*")).thenReturn("bcrypt-hash");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        RegisterResponse response = authService.register("patient@example.com", "12345678", "Ana", "Paz",
                "+51987654321", "Clave123*");

        assertEquals(new RegisterResponse(21L, "patient@example.com", Role.PACIENTE), response);
        verify(passwordEncoder).encode("Clave123*");
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals("bcrypt-hash", userCaptor.getValue().getPasswordHash());
        assertNotEquals("Clave123*", userCaptor.getValue().getPasswordHash());
        assertEquals(Role.PACIENTE, userCaptor.getValue().getRole());
        verify(patientService).createProfile(savedUser, "12345678", "Ana", "Paz", "+51987654321");
    }

    @Test
    void rejectsRegistrationWhenEmailAlreadyExists() {
        when(userRepository.existsByEmail("patient@example.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> authService.register("patient@example.com", "12345678", "Ana", "Paz",
                        "+51987654321", "Clave123*"));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void rejectsRegistrationWhenDniAlreadyExistsBeforeCreatingAccount() {
        when(userRepository.existsByEmail("patient@example.com")).thenReturn(false);
        when(patientService.dniExists("12345678")).thenReturn(true);

        assertThrows(PatientDniAlreadyExistsException.class,
                () -> authService.register("patient@example.com", "12345678", "Ana", "Paz",
                        "+51987654321", "Clave123*"));
        verify(userRepository, never()).save(any(User.class));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loginIssuesAccessAndRefreshTokensAndStoresOnlyRefreshTokenHash() throws Exception {
        User patient = user(31L, "patient@example.com", "bcrypt-hash", Role.PACIENTE);
        when(userRepository.findByEmail("patient@example.com")).thenReturn(Optional.of(patient));
        when(passwordEncoder.matches("Clave123*", "bcrypt-hash")).thenReturn(true);
        when(jwtService.createAccessToken(patient)).thenReturn("access-jwt");

        LoginResponse response = authService.login("patient@example.com", "Clave123*");

        assertEquals("access-jwt", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(900, response.expiresIn());
        assertEquals(new AuthenticatedUserResponse(31L, "patient@example.com", Role.PACIENTE), response.user());
        ArgumentCaptor<RefreshToken> tokenCaptor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(tokenCaptor.capture());
        RefreshToken storedToken = tokenCaptor.getValue();
        assertEquals(hash(response.refreshToken()), storedToken.getTokenHash());
        assertNotEquals(response.refreshToken(), storedToken.getTokenHash());
        assertEquals(LocalDateTime.now(CLOCK).plusDays(30), storedToken.getExpiresAt());
    }

    @Test
    void rejectsInvalidOrDisabledUserCredentials() throws Exception {
        User disabledPatient = user(32L, "disabled@example.com", "bcrypt-hash", Role.PACIENTE);
        disabledPatient.setEnabled(false);
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("disabled@example.com")).thenReturn(Optional.of(disabledPatient));

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login("unknown@example.com", "wrong-password"));
        assertThrows(InvalidCredentialsException.class,
                () -> authService.login("disabled@example.com", "Clave123*"));
        verify(refreshTokenRepository, never()).save(any(RefreshToken.class));
    }

    @Test
    void refreshIssuesNewAccessTokenWithoutRotatingRefreshToken() throws Exception {
        User patient = user(41L, "patient@example.com", "bcrypt-hash", Role.PACIENTE);
        RefreshToken storedToken = new RefreshToken(patient, hash("refresh-value"),
                LocalDateTime.now(CLOCK).plusDays(1));
        when(refreshTokenRepository.findByTokenHash(hash("refresh-value"))).thenReturn(Optional.of(storedToken));
        when(jwtService.createAccessToken(patient)).thenReturn("new-access-jwt");

        RefreshResponse response = authService.refresh("refresh-value");

        assertEquals(new RefreshResponse("new-access-jwt", "Bearer", 900), response);
        verify(refreshTokenRepository, never()).save(any(RefreshToken.class));
    }

    @Test
    void rejectsExpiredOrRevokedRefreshTokens() throws Exception {
        User patient = user(42L, "patient@example.com", "bcrypt-hash", Role.PACIENTE);
        RefreshToken expired = new RefreshToken(patient, hash("expired"), LocalDateTime.now(CLOCK).minusSeconds(1));
        RefreshToken revoked = new RefreshToken(patient, hash("revoked"), LocalDateTime.now(CLOCK).plusDays(1));
        revoked.revoke();
        when(refreshTokenRepository.findByTokenHash(hash("expired"))).thenReturn(Optional.of(expired));
        when(refreshTokenRepository.findByTokenHash(hash("revoked"))).thenReturn(Optional.of(revoked));

        assertThrows(RefreshTokenInvalidException.class, () -> authService.refresh("expired"));
        assertThrows(RefreshTokenInvalidException.class, () -> authService.refresh("revoked"));
    }

    @Test
    void logoutRevokesRefreshTokenOwnedByAuthenticatedUser() throws Exception {
        User patient = user(51L, "patient@example.com", "bcrypt-hash", Role.PACIENTE);
        RefreshToken storedToken = new RefreshToken(patient, hash("refresh-value"),
                LocalDateTime.now(CLOCK).minusDays(1));
        when(refreshTokenRepository.findByTokenHash(hash("refresh-value"))).thenReturn(Optional.of(storedToken));

        authService.logout("refresh-value", 51L);

        assertTrue(storedToken.isRevoked());
        verify(refreshTokenRepository).save(storedToken);
    }

    @Test
    void logoutRejectsRefreshTokenOwnedByAnotherUser() throws Exception {
        User patient = user(52L, "patient@example.com", "bcrypt-hash", Role.PACIENTE);
        RefreshToken storedToken = new RefreshToken(patient, hash("refresh-value"),
                LocalDateTime.now(CLOCK).plusDays(1));
        when(refreshTokenRepository.findByTokenHash(hash("refresh-value"))).thenReturn(Optional.of(storedToken));

        assertThrows(RefreshTokenInvalidException.class, () -> authService.logout("refresh-value", 99L));
        assertFalse(storedToken.isRevoked());
        verify(refreshTokenRepository, never()).save(any(RefreshToken.class));
    }

    private static User user(Long id, String email, String passwordHash, Role role) throws Exception {
        User user = new User(email, passwordHash, role);
        Field idField = User.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(user, id);
        return user;
    }

    private static String hash(String token) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(token.getBytes(StandardCharsets.UTF_8)));
    }
}
