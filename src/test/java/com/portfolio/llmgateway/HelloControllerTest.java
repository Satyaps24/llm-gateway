package com.portfolio.llmgateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HelloController.class)
class HelloControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ChatService chatService;

    @Test
    void helloEndpointReturnsRunningMessage() throws Exception {
        mockMvc.perform(get("/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Your LLM Gateway is running!"));
    }

    @Test
    void chatEndpointReturnsServiceReply() throws Exception {
        when(chatService.getReply(any(ChatRequest.class)))
                .thenReturn(Map.of(
                        "reply", "Fake test reply",
                        "modelUsed", "test-provider"
                ));

        mockMvc.perform(post("/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "Hello",
                                  "simulatePrimaryFailure": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply").value("Fake test reply"))
                .andExpect(jsonPath("$.modelUsed").value("test-provider"));
    }

    @Test
    void chatEndpointRejectsBlankMessage() throws Exception {
        mockMvc.perform(post("/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "",
                                  "simulatePrimaryFailure": false
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void chatEndpointReturnsBadGatewayWhenProvidersAreUnavailable() throws Exception {
        when(chatService.getReply(any(ChatRequest.class)))
                .thenThrow(new IllegalStateException("Backup provider failed"));

        mockMvc.perform(post("/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "Hello",
                                  "simulatePrimaryFailure": false
                                }
                                """))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").value(
                        "Both AI providers are currently unavailable. Please try again later."
                ));
    }
}
