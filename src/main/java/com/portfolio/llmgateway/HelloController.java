package com.portfolio.llmgateway;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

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
    public Map<String, String> chat(@RequestBody ChatRequest request) {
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