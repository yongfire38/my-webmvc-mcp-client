package com.example.client.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.client.service.ChatService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Slf4j
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {
        log.info("Received chat request: {}", request.message());
        String response = chatService.chat(request.message());
        return new ChatResponse(response);
    }

    @GetMapping
    public ChatResponse chatByParam(@RequestParam String message) {
        log.info("Received chat request (GET): {}", message);
        String response = chatService.chat(message);
        return new ChatResponse(response);
    }

    // Request DTO
    public record ChatRequest(String message) {}

    // Response DTO
    public record ChatResponse(String response) {}
}
