package com.asistenteclinico.assistant.tools;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AssistantFunctionContractTests {

    private final JsonMapper objectMapper = JsonMapper.builder().build();

    @Test
    void publishesEightStrictVersionedFunctionDefinitionsWithoutDuplicatePatientRegistration() throws Exception {
        JsonNode contract = contract();

        assertEquals("1.1.0", contract.path("contract_version").asString());
        JsonNode tools = contract.path("tools");
        assertEquals(8, tools.size());
        Set<String> names = tools.findValuesAsString("name").stream().collect(Collectors.toSet());
        assertEquals(Set.of(
                "buscar_paciente_por_dni",
                "listar_doctores",
                "consultar_disponibilidad",
                "reservar_horario",
                "registrar_cita",
                "cancelar_reserva",
                "cancelar_cita",
                "consultar_cita_por_id"), names);

        for (JsonNode tool : tools) {
            assertEquals("function", tool.path("type").asString());
            assertTrue(tool.path("strict").booleanValue());
            assertEquals("object", tool.path("parameters").path("type").asString());
            assertFalse(tool.path("parameters").path("additionalProperties").booleanValue());
        }
    }

    @Test
    void systemPromptEnforcesConfirmationMedicalAndResultTruthfulnessRules() throws Exception {
        String prompt = contract().path("system_prompt").asString();

        assertNotNull(prompt);
        assertTrue(prompt.contains("confirmación explícita"));
        assertTrue(prompt.contains("registrar_cita"));
        assertTrue(prompt.contains("No diagnostiques"));
        assertTrue(prompt.contains("resultado exitoso"));
        assertTrue(prompt.contains("CONFIRMADA"));
    }

    @Test
    void availabilityToolRequiresDoctorAndIsoDateWithoutAdditionalArguments() throws Exception {
        JsonNode tools = contract().path("tools");
        JsonNode availability = tools.get(2);
        assertEquals("consultar_disponibilidad", availability.path("name").asString());
        assertEquals(2, availability.path("parameters").path("required").size());
        assertEquals("doctor_id", availability.path("parameters").path("required").get(0).asString());
        assertEquals("date", availability.path("parameters").path("required").get(1).asString());
        assertEquals("integer", availability.path("parameters").path("properties").path("doctor_id")
                .path("type").asString());
        assertEquals("^[0-9]{4}-[0-9]{2}-[0-9]{2}$", availability.path("parameters").path("properties")
                .path("date").path("pattern").asString());
        assertFalse(availability.path("parameters").path("additionalProperties").booleanValue());
    }

    private JsonNode contract() throws Exception {
        try (InputStream stream = getClass().getResourceAsStream("/assistant/v1/contract.json")) {
            assertNotNull(stream, "Version 1 assistant contract JSON must be on the classpath");
            return objectMapper.readTree(stream);
        }
    }
}
