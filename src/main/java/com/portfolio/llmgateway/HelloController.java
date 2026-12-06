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
        String reply = chatService.getReply(request);
        String modelUsed;

        if (request.simulatePrimaryFailure()) {
            modelUsed = "demo-backup";
        } else {
            modelUsed = "demo-primary";
        }
        return Map.of(
                "reply", reply,
                "modelUsed", modelUsed
        );
    }
}