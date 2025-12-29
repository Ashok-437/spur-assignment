package com.spur.service;

import com.openai.client.OpenAIClient;
import com.openai.models.ChatCompletion;
import com.openai.models.ChatCompletionCreateParams;
import com.openai.models.ChatCompletionAssistantMessageParam;
import com.openai.models.ChatCompletionSystemMessageParam;
import com.openai.models.ChatCompletionUserMessageParam;
import com.openai.models.ChatCompletionMessageParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LlmService {

    private final OpenAIClient client;

    @Value("${openai.api.key}")
    private String apiKey;

    @Value("${openai.model}")
    private String model;

    @Value("${llm.max-tokens}")
    private int maxTokens;

    @Value("${llm.temperature}")
    private double temperature;

    private static final String SYSTEM_PROMPT = """
        You are a helpful customer support agent for a small e-commerce store.

        Store Information:
        - Shipping Policy: Free shipping on orders over $50, standard 5-7 business days
        - Return Policy: 30-day returns for unused items with original packaging
        - Support Hours: Monday-Friday 9AM-6PM EST
        - We ship to USA, Canada, and selected international locations
        - Payment Methods: Credit card, PayPal, Apple Pay, Google Pay

        Guidelines:
        - Keep responses concise and helpful
        - If you don't know something, say so and suggest contacting support
        - Be friendly and professional
        - Ask clarifying questions if needed
        """;

    public String generateReply(List<String> history, String userMessage) {
        try {

            List<ChatCompletionMessageParam> messages = buildChatHistory(history, userMessage);

            ChatCompletion completion = client.chat().completions().create(
                    ChatCompletionCreateParams.builder()
                            .model(model)
                            .messages(messages)
                            .maxTokens(maxTokens)
                            .temperature(temperature)
                            .build()
            );

            String reply = completion.choices().get(0).message().content()
                    .orElse("I'm unable to process your request at the moment.");
            return reply.trim();
        } catch (Exception e) {
            log.error("Error calling LLM API", e);
            return handleLlmError(e);
        }
    }

    private List<ChatCompletionMessageParam> buildChatHistory(List<String> history, String userMessage) {
        List<ChatCompletionMessageParam> messages = new ArrayList<>();

        // Add system prompt
        messages.add(ChatCompletionMessageParam.ofChatCompletionSystemMessageParam(
                ChatCompletionSystemMessageParam.builder()
                        .role(ChatCompletionSystemMessageParam.Role.of("system"))
                        .content(ChatCompletionSystemMessageParam.Content.ofTextContent(SYSTEM_PROMPT))
                        .build()
        ));

        // Add conversation history (limited to last 10 messages for cost control)
        int startIdx = Math.max(0, history.size() - 10);
        for (int i = startIdx; i < history.size(); i++) {
            String msg = history.get(i);
            String[] parts = msg.split("\\|", 2);
            if (parts.length == 2) {
                if ("USER".equals(parts[0])) {
                    messages.add(ChatCompletionMessageParam.ofChatCompletionUserMessageParam(
                            ChatCompletionUserMessageParam.builder()
                                    .role(ChatCompletionUserMessageParam.Role.of("user"))
                                    .content(ChatCompletionUserMessageParam.Content.ofTextContent(parts[1]))
                                    .build()
                    ));
                } else if ("AI".equals(parts[0])) {
                    messages.add(ChatCompletionMessageParam.ofChatCompletionAssistantMessageParam(
                            ChatCompletionAssistantMessageParam.builder()
                                    .role(ChatCompletionAssistantMessageParam.Role.of("assistant"))
                                    .content(ChatCompletionAssistantMessageParam.Content.ofTextContent(parts[1]))
                                    .build()
                    ));
                }
            }
        }

        // Add current user message
        messages.add(ChatCompletionMessageParam.ofChatCompletionUserMessageParam(
                ChatCompletionUserMessageParam.builder()
                        .role(ChatCompletionUserMessageParam.Role.of("user"))
                        .content(ChatCompletionUserMessageParam.Content.ofTextContent(userMessage))
                        .build()
        ));

        return messages;
    }

    private String handleLlmError(Exception e) {
        String errorMsg = e.getMessage();
        if (errorMsg != null) {
            if (errorMsg.contains("401") || errorMsg.contains("invalid_api_key")) {
                return "API authentication failed. Please check your API key.";
            } else if (errorMsg.contains("429")) {
                return "Too many requests. Please try again in a moment.";
            } else if (errorMsg.contains("timeout")) {
                return "Request timeout. Please try again.";
            }
        }
        return "I'm having trouble processing your request. Please try again later.";
    }
}