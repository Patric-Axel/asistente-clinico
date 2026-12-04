package com.asistenteclinico.assistant.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AssistantFunctionContractTests {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void publishesNineStrictVersionedFunctionDefinitions() throws Exception {
        JsonNode contract = contract();

        assertEquals("1.0.0", contract.path("contract_version").asText());
        JsonNode tools = contract.path("tools");
        assertEquals(9, tools.size());
        Set<String> names = tools.findValuesAsText("name").stream().collect(Collectors.toSet());
        assertEquals(Set.of(
                "registrar_paciente",
                "buscar_paciente_por_dni",
                "listar_doctores",
                "consultar_disponibilidad",
                "reservar_horario",
                "registrar_cita",
                "cancelar_reserva",
                "cancelar_cita",
                "consultar_cita_por_id"), names);

        for (JsonNode tool : tools) {
            assertEquals("function", tool.path("type").asText());
            assertTrue(tool.path("strict").asBoolean());
            assertEquals("object", tool.path("parameters").path("type").asText());
            assertFalse(tool.path("parameters").path("additionalProperties").asBoolean());
        }
    }

    @Test
    void systemPromptEnforcesConfirmationMedicalAndResultTruthfulnessRules() throws Exception {
        String prompt = contract().path("system_prompt").asText();

        assertNotNull(prompt);
        assertTrue(prompt.contains("confirmación explícita"));
        assertTrue(prompt.contains("registrar_cita"));
        assertTrue(prompt.contains("No diagnostiques"));
        assertTrue(prompt.contains("resultado exitoso"));
        assertTrue(prompt.contains("CONFIRMADA"));
    }

    private JsonNode contract() throws Exception {
        try (InputStream stream = getClass().getResourceAsStream("/assistant/v1/contract.json")) {
            assertNotNull(stream, "Version 1 assistant contract JSON must be on the classpath");
            return objectMapper.readTree(stream);
        }
    }
}
