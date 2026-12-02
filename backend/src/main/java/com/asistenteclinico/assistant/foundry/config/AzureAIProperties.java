package com.asistenteclinico.assistant.foundry.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "azure.ai")
public class AzureAIProperties {

    private String endpoint;
    private String key;
    private String model;
    private  String version;
}