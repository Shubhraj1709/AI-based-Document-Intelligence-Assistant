
package com.aiassistant.documentintelligence.service;

import com.aiassistant.documentintelligence.entity.Conversation;
import com.aiassistant.documentintelligence.repository.ConversationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;

import java.util.List;

@Service
@Transactional
public class ConversationService {

    private final ConversationRepository conversationRepository;

    public ConversationService(
            ConversationRepository conversationRepository) {

        this.conversationRepository = conversationRepository;
    }

    // 1. Create a new conversation
    public Conversation createConversation(String title) {

        Conversation conversation = new Conversation();

        if (title == null || title.isBlank()) {
            conversation.setTitle("New Chat");
        } else {
            conversation.setTitle(title.trim());
        }

        return conversationRepository.save(conversation);
    }

    // 2. Get all conversations
    @Transactional(readOnly = true)
    public List<Conversation> getAllConversations() {

        return conversationRepository
                .findAllByOrderByUpdatedAtDesc();
    }

    // 3. Get conversation by ID
    @Transactional(readOnly = true)
    public Conversation getConversationById(Long id) {

        return conversationRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Conversation not found with ID: " + id
                        ));
    }

    // 4. Rename conversation
    public Conversation renameConversation(
            Long id, String newTitle) {

        if (newTitle == null || newTitle.isBlank()) {
            throw new IllegalArgumentException(
                    "Conversation title cannot be empty"
            );
        }

        Conversation conversation = getConversationById(id);

        conversation.setTitle(newTitle.trim());
        conversation.updateLastActivity();

        return conversationRepository.save(conversation);
    }

    // 5. Delete conversation
    public void deleteConversation(Long id) {

        if (!conversationRepository.existsById(id)) {
            throw new EntityNotFoundException(
                    "Conversation not found with ID: " + id
            );
        }

        conversationRepository.deleteById(id);
    }
}
