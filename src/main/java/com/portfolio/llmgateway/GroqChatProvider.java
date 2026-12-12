package com.portfolio.llmgateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;

@Component("backupChatProvider")
public class GroqChatProvider implements ChatProvider {

    private static final String MODEL_NAME = "openai/gpt-oss-20b";
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration RESPONSE_TIMEOUT = Duration.ofSeconds(30);

    private final RestClient restClient;

    public GroqChatProvider(@Value("${GROQ_API_KEY}") String apiKey) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(CONNECT_TIMEOUT)
                .build();

        JdkClientHttpRequestFactory requestFactory =
                new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(RESPONSE_TIMEOUT);

        this.restClient = RestClient.builder()
                .baseUrl("https://api.groq.com/openai/v1")
                .requestFactory(requestFactory)
                .defaultHeader(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + apiKey
                )
                .build();
    }

    @Override
    public String providerName() {
        return "groq/" + MODEL_NAME;
    }

    @Override
    public String generateReply(String message) {
        ChatCompletionRequest request = new ChatCompletionRequest(
                MODEL_NAME,
                List.of(new RequestMessage("user", message))
        );

        ChatCompletionResponse response;

        try {
            response = restClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(ChatCompletionResponse.class);
        } catch (RuntimeException exception) {
            throw new IllegalStateException(
                    "The Groq backup provider could not generate a reply.",
                    exception
            );
        }

        if (response == null
                || response.choices() == null
                || response.choices().isEmpty()
                || response.choices().get(0).message() == null
                || response.choices().get(0).message().content() == null
                || response.choices().get(0).message().content().isBlank()) {
            throw new IllegalStateException(
                    "Groq returned an empty or incomplete response."
            );
        }

        return response.choices().get(0).message().content();
    }

    private record ChatCompletionRequest(
            String model,
            List<RequestMessage> messages
    ) {}

    private record RequestMessage(
            String role,
            String content
    ) {}

    private record ChatCompletionResponse(
            List<Choice> choices
    ) {}

    private record Choice(
            ResponseMessage message
    ) {}

    private record ResponseMessage(
            String content
    ) {}
}
