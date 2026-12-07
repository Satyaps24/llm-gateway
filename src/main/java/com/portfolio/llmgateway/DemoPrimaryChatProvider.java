package com.portfolio.llmgateway;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.stereotype.Component;

@Component("primaryChatProvider")
public class DemoPrimaryChatProvider implements ChatProvider {

    private static final String MODEL_NAME = "gemini-3.8-flash";

    private final Client client = new Client();

    @Override
    public String providerName() {
        return MODEL_NAME;
    }

    @Override
    public String generateReply(String message) {
        try {
            GenerateContentResponse response =
                    client.models.generateContent(MODEL_NAME, message, null);

            return response.text();
        } catch (RuntimeException exception) {
            throw new IllegalStateException(
                    "The Gemini primary provider could not generate a reply.",
                    exception
            );
        }
    }
}