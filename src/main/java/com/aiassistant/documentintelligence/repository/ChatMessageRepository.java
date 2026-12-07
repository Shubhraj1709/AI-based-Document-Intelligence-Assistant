
package com.aiassistant.documentintelligence.repository;

import com.aiassistant.documentintelligence.entity.ChatMessage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository
        extends JpaRepository<ChatMessage, Long> {

    // Retrieve all messages belonging to a conversation
    List<ChatMessage> findByConversation_IdOrderByCreatedAtAsc(
            Long conversationId
    );

}
