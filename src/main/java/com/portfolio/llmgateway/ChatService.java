package com.portfolio.llmgateway;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Map;


@Service
public class ChatService {

    private final ChatProvider primaryProvider;
    private final ChatProvider backupProvider;

    public ChatService(
            @Qualifier("primaryChatProvider") ChatProvider primaryProvider,
            @Qualifier("backupChatProvider") ChatProvider backupProvider) {
        this.primaryProvider = primaryProvider;
        this.backupProvider = backupProvider;
    }

    public Map<String, String> getReply(ChatRequest Request) {
        try {
            if (Request.simulatePrimaryFailure()) {
                throw new IllegalStateException("Simulated primary model failure");
            }
            String reply = primaryProvider.generateReply(Request.message());

            return Map.of(
                    "reply", reply,
                    "modelUsed", primaryProvider.providerName()
            );
        } catch (IllegalStateException exception) {
            String reply = backupProvider.generateReply(Request.message());

            return Map.of(
                    "reply", reply,
                    "modelUsed", backupProvider.providerName()
            );
        }
    }
}