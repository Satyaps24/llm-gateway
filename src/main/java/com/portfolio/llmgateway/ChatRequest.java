package com.portfolio.llmgateway;

public record ChatRequest(String message, boolean simulatePrimaryFailure) {

}
