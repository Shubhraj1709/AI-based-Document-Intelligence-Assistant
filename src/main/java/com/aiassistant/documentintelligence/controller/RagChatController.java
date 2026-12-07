package com.aiassistant.documentintelligence.controller;

import com.aiassistant.documentintelligence.dto.RagChatRequest;
import com.aiassistant.documentintelligence.service.RagChatService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/rag")
@CrossOrigin(origins = "*")
public class RagChatController {

    private final RagChatService ragChatService;

    public RagChatController(RagChatService ragChatService) {
        this.ragChatService = ragChatService;
    }

    // Existing endpoint - kept for backward compatibility
    @GetMapping("/ask")
    public ResponseEntity<Map<String, Object>> askQuestion(
            @RequestParam String question) {

        Map<String, Object> response =
                ragChatService.askQuestion(question);

        return ResponseEntity.ok(response);
    }

    // New endpoint - supports conversation history
    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(
            @Valid @RequestBody RagChatRequest request) {

        Map<String, Object> response =
                ragChatService.chat(
                        request.conversationId(),
                        request.question()
                );

        return ResponseEntity.ok(response);
    }
}