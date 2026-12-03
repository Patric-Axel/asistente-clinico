package com.asistenteclinico.auth.service;

import com.asistenteclinico.auth.dto.AuthenticatedUserResponse;
import com.asistenteclinico.auth.dto.LoginResponse;
import com.asistenteclinico.auth.dto.RefreshResponse;
import com.asistenteclinico.auth.dto.RegisterResponse;
import com.asistenteclinico.auth.model.RefreshToken;
import com.asistenteclinico.auth.model.Role;
import com.asistenteclinico.auth.model.User;
import com.asistenteclinico.auth.repository.RefreshTokenRepository;
import com.asistenteclinico.auth.repository.UserRepository;
import com.asistenteclinico.auth.exception.EmailAlreadyExistsException;
import com.asistenteclinico.auth.exception.InvalidCredentialsException;
import com.asistenteclinico.auth.exception.RefreshTokenInvalidException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class AuthService {

    private static final long ACCESS_TOKEN_LIFETIME_SECONDS = 900;
    private static final String TOKEN_TYPE = "Bearer";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final Clock clock;
    private final Duration refreshTokenLifetime;

    public AuthService(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            Clock clock,
            @Value("${auth.refresh-token.lifetime}") Duration refreshTokenLifetime) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.clock = clock;
        this.refreshTokenLifetime = refreshTokenLifetime;
    }

    @Transactional
    public RegisterResponse register(String email, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException();
        }

        User user = new User(email, passwordEncoder.encode(password), Role.PACIENTE);
        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException exception) {
            throw new EmailAlreadyExistsException();
        }
        return new RegisterResponse(user.getId(), user.getEmail(), user.getRole());
    }

    @Transactional
    public LoginResponse login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .filter(User::isEnabled)
                .filter(candidate -> passwordEncoder.matches(password, candidate.getPasswordHash()))
                .orElseThrow(InvalidCredentialsException::new);

        String refreshToken = newRefreshToken();
        LocalDateTime now = LocalDateTime.now(clock);
        refreshTokenRepository.save(new RefreshToken(
                user,
                hashToken(refreshToken),
                now.plus(refreshTokenLifetime)));

        return new LoginResponse(
                jwtService.createAccessToken(user),
                refreshToken,
                TOKEN_TYPE,
                ACCESS_TOKEN_LIFETIME_SECONDS,
                new AuthenticatedUserResponse(user.getId(), user.getEmail(), user.getRole()));
    }

    @Transactional(readOnly = true)
    public RefreshResponse refresh(String rawRefreshToken) {
        RefreshToken storedToken = findValidRefreshToken(rawRefreshToken);
        if (!storedToken.getUser().isEnabled()) {
            throw new RefreshTokenInvalidException();
        }
        return new RefreshResponse(
                jwtService.createAccessToken(storedToken.getUser()),
                TOKEN_TYPE,
                ACCESS_TOKEN_LIFETIME_SECONDS);
    }

    @Transactional
    public void logout(String rawRefreshToken, Long authenticatedUserId) {
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(hashToken(rawRefreshToken))
                .filter(token -> token.getUser().getId().equals(authenticatedUserId))
                .orElseThrow(RefreshTokenInvalidException::new);
        if (!storedToken.isRevoked()) {
            storedToken.revoke();
            refreshTokenRepository.save(storedToken);
        }
    }

    private RefreshToken findValidRefreshToken(String rawRefreshToken) {
        LocalDateTime now = LocalDateTime.now(clock);
        return refreshTokenRepository.findByTokenHash(hashToken(rawRefreshToken))
                .filter(token -> !token.isRevoked() && token.getExpiresAt().isAfter(now))
                .orElseThrow(RefreshTokenInvalidException::new);
    }

    private static String newRefreshToken() {
        byte[] tokenBytes = new byte[32];
        SECURE_RANDOM.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }

    private static String hashToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }
}
