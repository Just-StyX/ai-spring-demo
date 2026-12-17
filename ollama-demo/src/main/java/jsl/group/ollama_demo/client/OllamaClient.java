package jsl.group.ollama_demo.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import jsl.group.ollama_demo.config.OllamaProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class OllamaClient {

    private final WebClient webClient;
    private final OllamaProperties properties;

    public OllamaClient(WebClient.Builder webClientBuilder, OllamaProperties properties) {
        this.properties = properties;
        this.webClient = webClientBuilder
                .baseUrl(properties.baseUrl())
                .build();
    }

    public Mono<List<String>> listModels() {
        return webClient.get()
                .uri("/tags")
                .retrieve()
                .bodyToMono(TagsResponse.class)
                .map(res -> res.models() == null
                        ? List.of()
                        : res.models().stream().map(ModelInfo::name).toList());
    }

    public Mono<String> chat(List<ChatMessage> conversationHistory) {
        return webClient.post()
                .uri("/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(buildRequest(
                        conversationHistory,
                        properties.modelName(),
                        false,
                        properties.systemPrompt()
                ))
                .retrieve()
                .bodyToMono(ChatResponse.class)
                .map(res -> res.message().content());
    }

    public Flux<String> streamChat(List<ChatMessage> history) {
        return streamChat(history, null, null);
    }

    public Flux<String> streamChat(List<ChatMessage> history, String modelOverride) {
        return streamChat(history, modelOverride, null);
    }

    public Flux<String> streamChat(
            List<ChatMessage> history, String modelOverride, String systemPromptOverride) {
        String activeModel = (modelOverride != null && !modelOverride.isBlank())
                ? modelOverride : properties.modelName();
        String activePrompt = (systemPromptOverride != null && !systemPromptOverride.isBlank())
                ? systemPromptOverride : properties.systemPrompt();
        return webClient.post()
                .uri("/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_NDJSON)
                .bodyValue(buildRequest(history, activeModel, true, activePrompt))
                .retrieve()
                .bodyToFlux(ChatResponse.class)
                .takeUntil(ChatResponse::done)
                .map(res -> res.message() != null ? res.message().content() : "")
                .filter(token -> !token.isEmpty());
    }

    private ChatRequest buildRequest(List<ChatMessage> history, String model, boolean stream, String systemPrompt) {
        List<ChatMessage> fullMessages = new ArrayList<>();
        if (systemPrompt!= null && !systemPrompt.isBlank()) {
            fullMessages.add(ChatMessage.system(systemPrompt));
        }
        fullMessages.addAll(history);

        return new ChatRequest(
                model,
                fullMessages,
                stream,
                Map.of("temperature", properties.temperature())
        );
    }


    // --- DTO Records ---

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public record ChatMessage(
            String role,
            String content,
            List<String> images
    ) {
        public ChatMessage(String role, String content) {
            this(role, content, null);
        }

        public static ChatMessage system(String content) {
            return new ChatMessage("system", content, null);
        }

        public static ChatMessage user(String content) {
            return new ChatMessage("user", content, null);
        }

        public static ChatMessage assistant(String content) {
            return new ChatMessage("assistant", content, null);
        }
    }

    record ChatRequest(
            String model,
            List<ChatMessage> messages,
            boolean stream,
            Map<String, Object> options
    ) {}

    record ChatResponse(ChatMessage message, boolean done) {}
    record TagsResponse(List<ModelInfo> models) {}
    record ModelInfo(String name) {}
}





