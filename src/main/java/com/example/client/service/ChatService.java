package com.example.client.service;

import java.util.Arrays;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatService {

    private final ChatModel chatModel;
    private final SyncMcpToolCallbackProvider toolCallbackProvider;

    public String chat(String userMessage) {
        log.info("User message: {}", userMessage);

        try {
            // MCP Tool Callbacks 가져오기
            var toolCallbacks = toolCallbackProvider.getToolCallbacks();
            log.info("Available tools: {}", Arrays.toString(toolCallbacks));

            // ToolCallingChatOptions에 Tool Callbacks 설정
            ToolCallingChatOptions options = ToolCallingChatOptions.builder()
                .toolCallbacks(toolCallbacks)
                .build();

            Prompt prompt = new Prompt(userMessage, options);

            ChatResponse response = chatModel.call(prompt);
            String answer = response.getResult().getOutput().getText();

            // <think> 태그 제거 (일부 LLM의 추론 과정 표시)
            answer = answer.replaceAll("<think>.*?</think>\\s*", "");

            log.info("AI response: {}", answer);
            return answer;

        } catch (Exception e) {
            log.error("Error during chat", e);
            return "오류가 발생했습니다: " + e.getMessage();
        }
    }
}
