package com.example.moneyMaker.controller;

import com.example.moneyMaker.dto.ChatRequest;
import com.example.moneyMaker.dto.ChatResponse;
import com.example.moneyMaker.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ChatResponse> getChatResponse(@RequestBody ChatRequest request) {
        ChatResponse response = chatService.getMultipleResponses(request.getPrompt());
        return ResponseEntity.ok(response);
    }
}