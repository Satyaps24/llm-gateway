package com.portfolio.llmgateway;

import org.springframework.stereotype.Component;

@Component("backupChatProvider")
public class DemoBackupChatProvider implements ChatProvider {

    @Override
    public String providerName() {
        return "demo-backup";
    }

    @Override
    public String generateReply(String message) {
        return "Backup demo reply to: " + message;
    }
}