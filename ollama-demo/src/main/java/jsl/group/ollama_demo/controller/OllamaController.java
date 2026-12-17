package jsl.group.ollama_demo.controller;

import java.util.List;
import java.util.Map;

import jsl.group.ollama_demo.client.OllamaClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/ai")
public class OllamaController {

    private final OllamaClient ollamaClient;

    public OllamaController(OllamaClient ollamaClient) {
        this.ollamaClient = ollamaClient;
    }

    @GetMapping("/models")
    public Mono<List<String>> models() {
        return ollamaClient.listModels();
    }

    @PostMapping("/chat")
    public Mono<String> chat(@RequestBody List<OllamaClient.ChatMessage> messages) {
        return ollamaClient.chat(messages);
    }

    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Map<String, String>> streamChat(
            @RequestBody StreamRequest request,
            @RequestParam(required = false) String model) {
        return ollamaClient.streamChat(request.messages(), model, request.systemPrompt())
                .map(token -> Map.of("token", token));
    }

    public record StreamRequest(
            List<OllamaClient.ChatMessage> messages,
            String systemPrompt
    ) {}
}

