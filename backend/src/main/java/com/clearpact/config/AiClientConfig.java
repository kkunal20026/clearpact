/**
 * @author Kumar.Kunal
 * File: AiClientConfig.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.config;

import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiClientConfig {

    private static final Logger logger = LoggerFactory.getLogger(AiClientConfig.class);

    @Bean
    public ChatClient clearPactChatClient(
            ClearPactProperties properties,
            ObjectProvider<OllamaChatModel> ollamaChatModelProvider,
            ObjectProvider<OpenAiChatModel> openAiChatModelProvider) {

        String configuredProvider = properties.ai().provider() != null
                ? properties.ai().provider().trim().toLowerCase(Locale.ROOT)
                : "ollama";

        ChatModel selectedModel = switch (configuredProvider) {
            case "ollama" -> {
                OllamaChatModel model = ollamaChatModelProvider.getIfAvailable();
                if (model == null) {
                    throw new IllegalStateException("OllamaChatModel bean is unavailable for provider=ollama");
                }
                yield model;
            }
            case "openai" -> {
                OpenAiChatModel model = openAiChatModelProvider.getIfAvailable();
                if (model == null) {
                    throw new IllegalStateException("OpenAiChatModel bean is unavailable for provider=openai");
                }
                yield model;
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported clearpact.ai.provider value: " + configuredProvider + ". Expected 'ollama' or 'openai'.");
        };

        logger.info("Configured ClearPact ChatClient using provider={} modelClass={}",
                configuredProvider, selectedModel.getClass().getSimpleName());
        return ChatClient.builder(selectedModel).build();
    }
}
