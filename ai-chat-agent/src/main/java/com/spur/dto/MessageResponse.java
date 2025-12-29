package com.spur.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MessageResponse {
    private String reply;
    private String sessionId;
    private String conversationId;
    private long timestamp;
}