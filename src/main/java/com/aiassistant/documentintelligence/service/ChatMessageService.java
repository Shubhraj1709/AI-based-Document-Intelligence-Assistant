
package com.aiassistant.documentintelligence.service;

import com.aiassistant.documentintelligence.entity.ChatMessage;
import com.aiassistant.documentintelligence.entity.Conversation;
import com.aiassistant.documentintelligence.entity.MessageRole;

import com.aiassistant.documentintelligence.repository.ChatMessageRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ChatMessageService {

    private final ChatMessageRepository chatMessageRepository;
    private final ConversationService conversationService;

    public ChatMessageService(
            ChatMessageRepository chatMessageRepository,
            ConversationService conversationService) {

        this.chatMessageRepository = chatMessageRepository;
        this.conversationService = conversationService;
    }

    // 1. Save a chat message
    public ChatMessage saveMessage(
            Long conversationId,
            MessageRole role,
            String content,
            List<Map<String, Object>> sources) {

        Conversation conversation =
                conversationService.getConversationById(conversationId);

        ChatMessage message = new ChatMessage();

        message.setConversation(conversation);
        message.setRole(role);
        message.setContent(content);
        message.setSources(
                sources == null ? List.of() : sources
        );

        conversation.updateLastActivity();

        return chatMessageRepository.save(message);
    }

    // 2. Retrieve messages for a conversation
    @Transactional(readOnly = true)
    public List<ChatMessage> getMessages(Long conversationId) {

        // Verify conversation exists
        conversationService.getConversationById(conversationId);

        return chatMessageRepository
                .findByConversation_IdOrderByCreatedAtAsc(
                        conversationId
                );
    }
}
