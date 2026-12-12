package com.portfolio.llmgateway;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatServiceTest {

    @Test
    void usesPrimaryProviderForNormalRequest() {
        ChatProvider primaryProvider = mock(ChatProvider.class);
        ChatProvider backupProvider = mock(ChatProvider.class);

        when(primaryProvider.providerName()).thenReturn("gemini-3.8-flash");
        when(primaryProvider.generateReply("Explain vector search"))
                .thenReturn("Gemini's explanation");

        ChatService chatService =
                new ChatService(primaryProvider, backupProvider);

        ChatRequest request =
                new ChatRequest("Explain vector search", false);

        Map<String, String> result = chatService.getReply(request);

        assertEquals("Gemini's explanation", result.get("reply"));
        assertEquals("gemini-3.8-flash", result.get("modelUsed"));
        verify(backupProvider, never()).generateReply("Explain vector search");
    }

    @Test
    void usesBackupWhenFailureIsSimulated() {
        ChatProvider primaryProvider = mock(ChatProvider.class);
        ChatProvider backupProvider = mock(ChatProvider.class);

        when(backupProvider.providerName()).thenReturn("demo-backup");
        when(backupProvider.generateReply("Explain vector search"))
                .thenReturn("Backup explanation");

        ChatService chatService =
                new ChatService(primaryProvider, backupProvider);

        ChatRequest request =
                new ChatRequest("Explain vector search", true);

        Map<String, String> result = chatService.getReply(request);

        assertEquals("Backup explanation", result.get("reply"));
        assertEquals("demo-backup", result.get("modelUsed"));
        verify(primaryProvider, never()).generateReply("Explain vector search");
    }

    @Test
    void usesBackupWhenPrimaryProviderThrowsAnError() {
        ChatProvider primaryProvider = mock(ChatProvider.class);
        ChatProvider backupProvider = mock(ChatProvider.class);

        when(primaryProvider.generateReply("Explain vector search"))
                .thenThrow(new IllegalStateException("Gemini request failed"));
        when(backupProvider.providerName()).thenReturn("demo-backup");
        when(backupProvider.generateReply("Explain vector search"))
                .thenReturn("Backup explanation");

        ChatService chatService =
                new ChatService(primaryProvider, backupProvider);

        ChatRequest request =
                new ChatRequest("Explain vector search", false);

        Map<String, String> result = chatService.getReply(request);

        assertEquals("Backup explanation", result.get("reply"));
        assertEquals("demo-backup", result.get("modelUsed"));
        verify(primaryProvider).generateReply("Explain vector search");
        verify(backupProvider).generateReply("Explain vector search");
    }

    @Test
    void throwsAnErrorWhenBothProvidersFail() {
        ChatProvider primaryProvider = mock(ChatProvider.class);
        ChatProvider backupProvider = mock(ChatProvider.class);

        when(primaryProvider.generateReply("Explain vector search"))
                .thenThrow(new IllegalStateException("Gemini request failed"));
        when(backupProvider.generateReply("Explain vector search"))
                .thenThrow(new IllegalStateException("Groq request failed"));

        ChatService chatService =
                new ChatService(primaryProvider, backupProvider);

        ChatRequest request =
                new ChatRequest("Explain vector search", false);

        assertThrows(
                IllegalStateException.class,
                () -> chatService.getReply(request)
        );
        verify(primaryProvider).generateReply("Explain vector search");
        verify(backupProvider).generateReply("Explain vector search");
    }
}
