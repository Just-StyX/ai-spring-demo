package jsl.group.ollama_demo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "app.ollama")
public record OllamaProperties(
        @DefaultValue("Ollama Local Chat") String title,
        @DefaultValue("http://localhost:11434/api") String baseUrl,
        @DefaultValue("gemma4:e4b") String modelName,
        @DefaultValue("0.7") double temperature,
        @DefaultValue("You are a helpful assistant.") String systemPrompt
) {}

