package com.spur.controller;

import com.spur.dto.ChatHistoryResponse;
import com.spur.dto.MessageRequest;
import com.spur.dto.MessageResponse;
import com.spur.service.ChatService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/chat")
@CrossOrigin(origins = "http://localhost:3000")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/message")
    public ResponseEntity<MessageResponse> sendMessage(@Valid @RequestBody MessageRequest request) {
        log.info("Received message: {}", request.getMessage());
        MessageResponse response = chatService.handleMessage(request.getMessage(), request.getSessionId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history/{sessionId}")
    public ResponseEntity<ChatHistoryResponse> getChatHistory(@PathVariable String sessionId) {
        log.info("Fetching history for session: {}", sessionId);
        ChatHistoryResponse response = chatService.getChatHistory(sessionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Chat service is running");
    }
}