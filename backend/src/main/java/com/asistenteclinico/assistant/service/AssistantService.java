package com.asistenteclinico.assistant.service;

import com.asistenteclinico.assistant.dto.AssistantResponse;
import com.asistenteclinico.assistant.dto.ChatMessageRequest;
import com.asistenteclinico.assistant.foundry.config.AzureAIProperties;
import tools.jackson.databind.ObjectMapper;
import com.openai.azure.credential.AzureApiKeyCredential;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.responses.ResponseCreateParams;
import com.openai.models.responses.FunctionTool;
import com.openai.models.responses.ResponseInputItem;
import com.openai.models.responses.ResponseFunctionToolCall;
import com.openai.models.responses.EasyInputMessage;
import com.openai.core.JsonValue;
import com.asistenteclinico.assistant.tools.AssistantToolExecutor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
public class AssistantService {

    private static final String CONTRACT_PATH = "assistant/v1/contract.json";

    private final AzureAIProperties properties;
    private final String systemPrompt;
    private final OpenAIClient client;
    private final AssistantToolExecutor toolExecutor;

    private static final int MAX_TOOL_ROUNDS = 3;

    @Autowired
    public AssistantService(AzureAIProperties properties, ObjectMapper objectMapper, AssistantToolExecutor toolExecutor) {
        this(properties, objectMapper, toolExecutor, OpenAIOkHttpClient.builder()
                .baseUrl(properties.getEndpoint())
                .credential(AzureApiKeyCredential.create(properties.getKey()))
                .build());
    }

    AssistantService(AzureAIProperties properties, ObjectMapper objectMapper,
                     AssistantToolExecutor toolExecutor, OpenAIClient client) {
        this.properties = properties;
        this.systemPrompt = loadSystemPrompt(objectMapper);
        this.toolExecutor = toolExecutor;
        this.client = client;
    }

    public AssistantResponse reply(List<ChatMessageRequest> messages, Long authenticatedUserId) {
        List<ResponseInputItem> input = new ArrayList<>();
        messages.forEach(message -> input.add(ResponseInputItem.ofEasyInputMessage(
                EasyInputMessage.builder()
                        .role(EasyInputMessage.Role.of(message.role()))
                        .content(message.content())
                        .build())));

        for (int round = 0; round <= MAX_TOOL_ROUNDS; round++) {
            var response = client.responses().create(ResponseCreateParams.builder()
                    .model(properties.getModel())
                    .instructions(systemPrompt + "\n\nEn esta version estan disponibles listar_doctores y consultar_disponibilidad. Para pacientes, reservas, confirmaciones o cancelaciones, indica que esa funcion aun no esta habilitada; no afirmes haber realizado acciones.")
                    .inputOfResponse(input)
                    .addTool(listDoctorsTool())
                    .addTool(availabilityTool())
                    .build());

            List<ResponseFunctionToolCall> calls = response.output().stream()
                    .flatMap(item -> item.functionCall().stream())
                    .toList();
            if (calls.isEmpty()) {
                String text = response.output().stream()
                        .flatMap(item -> item.message().stream())
                        .flatMap(message -> message.content().stream())
                        .flatMap(content -> content.outputText().stream())
                        .map(outputText -> outputText.text())
                        .collect(Collectors.joining());
                return new AssistantResponse(text);
            }
            if (round == MAX_TOOL_ROUNDS) {
                throw new IllegalStateException("Assistant exceeded the maximum number of tool calls");
            }
            calls.forEach(call -> {
                input.add(ResponseInputItem.ofFunctionCall(call));
                Object result = toolExecutor.execute(call.name(), call.arguments(), authenticatedUserId);
                input.add(ResponseInputItem.ofFunctionCallOutput(
                        ResponseInputItem.FunctionCallOutput.builder()
                                .callId(call.callId())
                                .outputAsJson(result)
                                .build()));
            });
        }
        throw new IllegalStateException("Assistant response could not be completed");
    }

    private static FunctionTool listDoctorsTool() {
        FunctionTool.Parameters parameters = FunctionTool.Parameters.builder()
                .putAdditionalProperty("type", JsonValue.from("object"))
                .putAdditionalProperty("properties", JsonValue.from(Map.of()))
                .putAdditionalProperty("required", JsonValue.from(List.of()))
                .putAdditionalProperty("additionalProperties", JsonValue.from(false))
                .build();
        return FunctionTool.builder()
                .name("listar_doctores")
                .description("Lista los doctores activos con su especialidad y horarios de atención.")
                .parameters(parameters)
                .strict(true)
                .build();
    }

    private static FunctionTool availabilityTool() {
        FunctionTool.Parameters parameters = FunctionTool.Parameters.builder()
                .putAdditionalProperty("type", JsonValue.from("object"))
                .putAdditionalProperty("properties", JsonValue.from(Map.of(
                        "doctor_id", Map.of("type", "integer", "minimum", 1),
                        "date", Map.of("type", "string", "pattern", "^[0-9]{4}-[0-9]{2}-[0-9]{2}$",
                                "description", "Fecha en formato YYYY-MM-DD."))))
                .putAdditionalProperty("required", JsonValue.from(List.of("doctor_id", "date")))
                .putAdditionalProperty("additionalProperties", JsonValue.from(false))
                .build();
        return FunctionTool.builder()
                .name("consultar_disponibilidad")
                .description("Consulta horarios disponibles de un doctor para una fecha actual o futura.")
                .parameters(parameters)
                .strict(true)
                .build();
    }

    private static String loadSystemPrompt(ObjectMapper objectMapper) {
        try (InputStream contract = new ClassPathResource(CONTRACT_PATH).getInputStream()) {
            return objectMapper.readTree(contract).path("system_prompt").asString();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load assistant system prompt", exception);
        }
    }
}
