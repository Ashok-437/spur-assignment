package com.spur.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class ChatHistoryResponse {
    private String sessionId;
    private String conversationId;
    private List<ChatMessage> messages;

    @Data
    @AllArgsConstructor
    public static class ChatMessage {
        private String id;
        private String sender; // "USER" or "AI"
        private String text;
        private long timestamp;
    }
}