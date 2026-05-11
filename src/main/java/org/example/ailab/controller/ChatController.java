package org.example.ailab.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import org.example.ailab.dto.ChatRequest;
import org.example.ailab.dto.ChatResponse;
import org.example.ailab.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Chat", description = "AI-chat endpoint")
public class ChatController {

    private final ChatService chatService;

    @Autowired
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @Operation(summary = "Send message to AI")
    @ApiResponse(responseCode = "200", description = "Ai answer returned")
    @ApiResponse(responseCode = "503", description = "Ai service down")
    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest chatRequest, HttpSession session) {
        ChatResponse response = chatService.chat(chatRequest, session);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/chat/history")
    public ResponseEntity<Object> getHistory(HttpSession session) {
        return ResponseEntity.ok(chatService.getHistory(session));
    }

    @PostMapping("/chat/new")
    public ResponseEntity<ChatResponse> newChat(HttpSession session) {
        return ResponseEntity.ok(chatService.startNewChat(session));
    }
}
