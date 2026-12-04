package com.asistenteclinico.assistant.service;

import com.asistenteclinico.assistant.dto.AssistantResponse;
import com.asistenteclinico.assistant.dto.ChatMessageRequest;
import com.asistenteclinico.assistant.foundry.config.AzureAIProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openai.azure.credential.AzureApiKeyCredential;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.responses.ResponseCreateParams;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AssistantService {

    private static final String CONTRACT_PATH = "assistant/v1/contract.json";

    private final AzureAIProperties properties;
    private final String systemPrompt;
    private final OpenAIClient client;

    public AssistantService(AzureAIProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.systemPrompt = loadSystemPrompt(objectMapper);
        this.client = OpenAIOkHttpClient.builder()
                .baseUrl(properties.getEndpoint())
                .credential(AzureApiKeyCredential.create(properties.getKey()))
                .build();
    }

    public AssistantResponse reply(List<ChatMessageRequest> messages, Long authenticatedUserId) {
        String input = messages.stream()
                .map(message -> message.role() + ": " + message.content())
                .collect(Collectors.joining("\n"));

        ResponseCreateParams params = ResponseCreateParams.builder()
                .model(properties.getModel())
                .instructions(systemPrompt)
                .input(input)
                .build();

        String response = client.responses()
                .create(params)
                .output()
                .stream()
                .flatMap(item -> item.message().stream())
                .flatMap(message -> message.content().stream())
                .flatMap(content -> content.outputText().stream())
                .map(text -> text.text())
                .collect(Collectors.joining());

        return new AssistantResponse(response);
    }

    private static String loadSystemPrompt(ObjectMapper objectMapper) {
        try (InputStream contract = new ClassPathResource(CONTRACT_PATH).getInputStream()) {
            return objectMapper.readTree(contract).path("system_prompt").asText();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load assistant system prompt", exception);
        }
    }
}
