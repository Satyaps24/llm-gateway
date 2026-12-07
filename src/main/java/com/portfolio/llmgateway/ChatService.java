package com.portfolio.llmgateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ChatService {

    private static final Logger logger =
            LoggerFactory.getLogger(ChatService.class);

    private final ChatProvider primaryProvider;
    private final ChatProvider backupProvider;

    public ChatService(
            @Qualifier("primaryChatProvider") ChatProvider primaryProvider,
            @Qualifier("backupChatProvider") ChatProvider backupProvider) {
        this.primaryProvider = primaryProvider;
        this.backupProvider = backupProvider;
    }

    public Map<String, String> getReply(ChatRequest request) {
        try {
            if (request.simulatePrimaryFailure()) {
                throw new IllegalStateException("Simulated primary model failure");
            }

            String reply = primaryProvider.generateReply(request.message());

            return Map.of(
                    "reply", reply,
                    "modelUsed", primaryProvider.providerName()
            );

        } catch (IllegalStateException exception) {
            logger.warn(
                    "Primary provider '{}' failed; switching to backup '{}'.",
                    primaryProvider.providerName(),
                    backupProvider.providerName(),
                    exception
            );

            String reply = backupProvider.generateReply(request.message());

            return Map.of(
                    "reply", reply,
                    "modelUsed", backupProvider.providerName()
            );
        }
    }
}