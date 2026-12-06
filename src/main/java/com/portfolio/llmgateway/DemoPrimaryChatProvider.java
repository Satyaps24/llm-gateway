package com.portfolio.llmgateway;

import org.springframework.stereotype.Component;

@Component("primaryChatProvider")
public class DemoPrimaryChatProvider implements ChatProvider {

    @Override
    public String providerName() {
        return "demo-primary";
    }

    @Override
    public String generateReply(String message) {
        return "Primary demo reply to: " + message;
    }
}