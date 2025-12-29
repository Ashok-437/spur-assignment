package com.spur.service;

import com.spur.dto.ChatHistoryResponse;
import com.spur.dto.MessageResponse;
import com.spur.entity.Conversation;
import com.spur.entity.Message;
import com.spur.repository.ConversationRepository;
import com.spur.repository.MessageRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class ChatService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final LlmService llmService;

    public ChatService(ConversationRepository conversationRepository,
                       MessageRepository messageRepository,
                       LlmService llmService) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.llmService = llmService;
    }

    public MessageResponse handleMessage(String userMessage, String sessionId) {
        // Get or create conversation
        String finalSessionId = sessionId != null ? sessionId : UUID.randomUUID().toString();
        Conversation conversation = conversationRepository.findBySessionId(finalSessionId)
                .orElseGet(() -> createNewConversation(finalSessionId));

        // Save user message
        Message userMsg = new Message();
        userMsg.setConversation(conversation);
        userMsg.setSender(Message.SenderType.USER);
        userMsg.setText(userMessage);
        messageRepository.save(userMsg);

        // Get conversation history
        List<Message> history = messageRepository.findByConversationIdOrderByTimestampAsc(conversation.getId());
        List<String> historyForLlm = history.stream()
                .map(m -> m.getSender().name() + "|" + m.getText())
                .collect(Collectors.toList());

        // Generate AI reply
        String aiReply = llmService.generateReply(historyForLlm, userMessage);

        // Save AI message
        Message aiMsg = new Message();
        aiMsg.setConversation(conversation);
        aiMsg.setSender(Message.SenderType.AI);
        aiMsg.setText(aiReply);
        messageRepository.save(aiMsg);

        return new MessageResponse(aiReply, finalSessionId, conversation.getId(), System.currentTimeMillis());
    }

    public ChatHistoryResponse getChatHistory(String sessionId) {
        // Return empty history if session doesn't exist (new conversation)
        Conversation conversation = conversationRepository.findBySessionId(sessionId).orElse(null);

        if (conversation == null) {
            return new ChatHistoryResponse(sessionId, null, new ArrayList<>());
        }

        List<Message> messages = messageRepository.findByConversationIdOrderByTimestampAsc(conversation.getId());

        List<ChatHistoryResponse.ChatMessage> chatMessages = messages.stream()
                .map(m -> new ChatHistoryResponse.ChatMessage(
                        m.getId(),
                        m.getSender().name(),
                        m.getText(),
                        m.getTimestamp().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                ))
                .collect(Collectors.toList());

        return new ChatHistoryResponse(sessionId, conversation.getId(), chatMessages);
    }

    private Conversation createNewConversation(String sessionId) {
        Conversation conversation = new Conversation();
        conversation.setSessionId(sessionId);
        return conversationRepository.save(conversation);
    }
}