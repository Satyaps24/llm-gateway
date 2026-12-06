package com.portfolio.llmgateway;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
public class HelloController {

    private final ChatService chatService;
    public HelloController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/hello")
    public Map<String, String> hello() {

        return Map.of("message", "Your LLM Gateway is running!");
    }

    @PostMapping("/chat")
    public Map<String, String> chat(@Valid @RequestBody ChatRequest request) {

    return chatService.getReply(request);
    }
}