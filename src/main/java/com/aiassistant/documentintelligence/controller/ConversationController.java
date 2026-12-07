
package com.aiassistant.documentintelligence.controller;

import com.aiassistant.documentintelligence.dto.*;
import com.aiassistant.documentintelligence.entity.Conversation;
import com.aiassistant.documentintelligence.entity.ChatMessage;
import com.aiassistant.documentintelligence.service.ConversationService;
import com.aiassistant.documentintelligence.service.ChatMessageService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conversations")
@CrossOrigin(origins = "*")
public class ConversationController {

    private final ConversationService conversationService;
    private final ChatMessageService chatMessageService;

    public ConversationController(
            ConversationService conversationService,
            ChatMessageService chatMessageService) {

        this.conversationService = conversationService;
        this.chatMessageService = chatMessageService;
    }

    // 1. Create new conversation
    @PostMapping
    public ResponseEntity<ConversationResponse> createConversation(
            @RequestBody CreateConversationRequest request) {

        Conversation conversation =
                conversationService.createConversation(
                        request.title()
                );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toConversationResponse(conversation));
    }

    // 2. Get all conversations
    @GetMapping
    public ResponseEntity<List<ConversationResponse>>
            getAllConversations() {

        List<ConversationResponse> conversations =
                conversationService.getAllConversations()
                        .stream()
                        .map(this::toConversationResponse)
                        .toList();

        return ResponseEntity.ok(conversations);
    }

    // 3. Get conversation by ID
    @GetMapping("/{id}")
    public ResponseEntity<ConversationResponse>
            getConversation(@PathVariable Long id) {

        Conversation conversation =
                conversationService.getConversationById(id);

        return ResponseEntity.ok(
                toConversationResponse(conversation)
        );
    }

    // 4. Get all messages of a conversation
    @GetMapping("/{id}/messages")
    public ResponseEntity<List<ChatMessageResponse>>
            getMessages(@PathVariable Long id) {

        List<ChatMessageResponse> messages =
                chatMessageService.getMessages(id)
                        .stream()
                        .map(this::toChatMessageResponse)
                        .toList();

        return ResponseEntity.ok(messages);
    }

    // 5. Rename conversation
    @PutMapping("/{id}")
    public ResponseEntity<ConversationResponse>
            renameConversation(
                    @PathVariable Long id,
                    @Valid @RequestBody RenameConversationRequest request) {

        Conversation conversation =
                conversationService.renameConversation(
                        id,
                        request.title()
                );

        return ResponseEntity.ok(
                toConversationResponse(conversation)
        );
    }

    // 6. Delete conversation
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteConversation(
            @PathVariable Long id) {

        conversationService.deleteConversation(id);

        return ResponseEntity.noContent().build();
    }

    // Convert Conversation entity to DTO
    private ConversationResponse toConversationResponse(
            Conversation conversation) {

        return new ConversationResponse(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt()
        );
    }

    // Convert ChatMessage entity to DTO
    private ChatMessageResponse toChatMessageResponse(
            ChatMessage message) {

        return new ChatMessageResponse(
                message.getId(),
                message.getRole(),
                message.getContent(),
                message.getSources(),
                message.getCreatedAt()
        );
    }
}
										