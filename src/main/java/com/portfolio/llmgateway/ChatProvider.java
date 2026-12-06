package com.portfolio.llmgateway;

public interface ChatProvider {

    String providerName();

    String generateReply(String message);
}