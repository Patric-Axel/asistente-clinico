package com.asistenteclinico.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserPersistenceMappingTests {

    @Test
    void mapsUserToUsersTableAndSchemaColumns() {
        Class<?> user = entity("com.asistenteclinico.auth.model.User");

        assertEquals("users", user.getAnnotation(Table.class).name());
        assertColumn(user, "email", "email", 120);
        assertColumn(user, "passwordHash", "password_hash", 100);
        assertColumn(user, "enabled", "enabled", 255);
        assertColumn(user, "createdAt", "created_at", 255);
        assertIdentityId(user);

        Field roleField = field(user, "role");
        assertEquals(EnumType.STRING, roleField.getAnnotation(Enumerated.class).value());
        assertEquals(Arrays.asList("PACIENTE", "RECEPCIONISTA"),
                Arrays.stream(roleField.getType().getEnumConstants()).map(Object::toString).toList());
        assertEquals("user", field(user, "refreshTokens").getAnnotation(OneToMany.class).mappedBy());
    }

    @Test
    void mapsRefreshTokenToRefreshTokensTableAndSchemaColumns() {
        Class<?> refreshToken = entity("com.asistenteclinico.auth.model.RefreshToken");

        assertEquals("refresh_tokens", refreshToken.getAnnotation(Table.class).name());
        assertColumn(refreshToken, "tokenHash", "token_hash", 100);
        assertColumn(refreshToken, "expiresAt", "expires_at", 255);
        assertColumn(refreshToken, "revoked", "revoked", 255);
        assertColumn(refreshToken, "createdAt", "created_at", 255);
        assertIdentityId(refreshToken);

        Field userField = field(refreshToken, "user");
        assertNotNull(userField.getAnnotation(ManyToOne.class));
        JoinColumn joinColumn = userField.getAnnotation(JoinColumn.class);
        assertNotNull(joinColumn);
        assertEquals("user_id", joinColumn.name());
        assertTrue(joinColumn.nullable() == false);
    }

    @Test
    void userExposesAuthenticationPropertiesForConstructionAndUpdates() {
        com.asistenteclinico.auth.model.User user = new com.asistenteclinico.auth.model.User(
                "patient@example.com", "encoded-password", com.asistenteclinico.auth.model.Role.PACIENTE);

        assertEquals("patient@example.com", user.getEmail());
        assertEquals("encoded-password", user.getPasswordHash());
        assertEquals(com.asistenteclinico.auth.model.Role.PACIENTE, user.getRole());
        assertTrue(user.isEnabled());

        user.setEmail("updated@example.com");
        user.setPasswordHash("new-encoded-password");
        user.setRole(com.asistenteclinico.auth.model.Role.RECEPCIONISTA);
        user.setEnabled(false);

        assertEquals("updated@example.com", user.getEmail());
        assertEquals("new-encoded-password", user.getPasswordHash());
        assertEquals(com.asistenteclinico.auth.model.Role.RECEPCIONISTA, user.getRole());
        assertFalse(user.isEnabled());
    }

    @Test
    void refreshTokenExposesStoredHashAndCanBeRevoked() {
        com.asistenteclinico.auth.model.User user = new com.asistenteclinico.auth.model.User(
                "patient@example.com", "encoded-password", com.asistenteclinico.auth.model.Role.PACIENTE);
        LocalDateTime expiry = LocalDateTime.of(2026, 12, 10, 12, 0);
        com.asistenteclinico.auth.model.RefreshToken refreshToken = new com.asistenteclinico.auth.model.RefreshToken(
                user, "sha256-hash", expiry);

        assertSame(user, refreshToken.getUser());
        assertEquals("sha256-hash", refreshToken.getTokenHash());
        assertEquals(expiry, refreshToken.getExpiresAt());
        assertFalse(refreshToken.isRevoked());

        refreshToken.revoke();

        assertTrue(refreshToken.isRevoked());
    }

    private static void assertColumn(Class<?> type, String fieldName, String columnName, int length) {
        Column column = field(type, fieldName).getAnnotation(Column.class);
        assertNotNull(column, fieldName + " must declare @Column");
        assertEquals(columnName, column.name());
        if (length != 255) {
            assertEquals(length, column.length());
        }
    }

    private static void assertIdentityId(Class<?> type) {
        Field id = field(type, "id");
        assertNotNull(id.getAnnotation(Id.class));
        assertEquals(GenerationType.IDENTITY, id.getAnnotation(GeneratedValue.class).strategy());
    }

    private static Class<?> entity(String className) {
        try {
            Class<?> type = Class.forName(className);
            assertNotNull(type.getAnnotation(Entity.class));
            return type;
        } catch (ClassNotFoundException exception) {
            throw new AssertionError("Expected entity class " + className, exception);
        }
    }

    private static Field field(Class<?> type, String fieldName) {
        try {
            return type.getDeclaredField(fieldName);
        } catch (NoSuchFieldException exception) {
            throw new AssertionError("Expected field " + fieldName + " on " + type.getName(), exception);
        }
    }
}
