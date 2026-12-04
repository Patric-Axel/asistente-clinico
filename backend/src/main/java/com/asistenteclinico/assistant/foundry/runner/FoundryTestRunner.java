package com.asistenteclinico.assistant.foundry.runner;

import com.asistenteclinico.assistant.foundry.config.AzureAIProperties;
import com.openai.azure.credential.AzureApiKeyCredential;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.responses.ResponseCreateParams;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "azure.ai", name = "smoke-test-enabled", havingValue = "true")
@Profile("!test") // No se ejecutará cuando el perfil 'test' esté activo
@RequiredArgsConstructor
public class FoundryTestRunner implements CommandLineRunner {

    private final AzureAIProperties properties;

    @Override
    public void run(String @NonNull ... args) throws Exception {

        System.out.println("=== PRUEBA FOUNDRY ===");
        System.out.println(properties.getEndpoint());
        System.out.println(properties.getModel());

        OpenAIClient client =
                OpenAIOkHttpClient.builder()
                        .baseUrl(properties.getEndpoint())
                        .credential(
                                AzureApiKeyCredential.create(
                                        properties.getKey()
                                )
                        )
                        .build();

        ResponseCreateParams params =
                ResponseCreateParams.builder()
                        .model(properties.getModel())
                        .input("Responde únicamente: Conexión exitosa")
                        .build();

        client.responses()
                .create(params)
                .output()
                .stream()
                .flatMap(item -> item.message().stream())
                .flatMap(message -> message.content().stream())
                .flatMap(content -> content.outputText().stream())
                .forEach(text ->
                        System.out.println(text.text()));
    }
}
