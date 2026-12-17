package jsl.group.ollama_demo.controller;

import jsl.group.ollama_demo.config.OllamaProperties;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    private final OllamaProperties properties;

    public PageController(OllamaProperties properties) {
        this.properties = properties;
    }

    @GetMapping("/")
    public String chatPage(Model model) {
        model.addAttribute("appTitle", properties.title());
        model.addAttribute("modelName", properties.modelName());
        model.addAttribute("defaultSystemPrompt", properties.systemPrompt());
        return "chat";
    }
}

