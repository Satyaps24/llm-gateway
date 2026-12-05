package com.portfolio.llmgateway;

import org.springframework.stereotype.Service;

import java.nio.channels.IllegalSelectorException;

@Service
public class ChatService {
    public String getReply(ChatRequest chatRequest){
        try{
            return callPrimary(chatRequest);
        }
        catch(IllegalStateException exception){
            return callBackup(chatRequest);
        }
    }

    private String callPrimary(ChatRequest request){
        if(request.simulatePrimaryFailure()){
            throw new IllegalStateException("Simulated primary failure");
        }
        return "Primary demo reply to:" +request.message();
    }

    private String callBackup(ChatRequest request){
        return "Backup demo reply to:" +request.message();
    }
}
