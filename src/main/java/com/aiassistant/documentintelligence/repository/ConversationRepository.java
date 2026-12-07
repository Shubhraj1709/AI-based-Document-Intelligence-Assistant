
package com.aiassistant.documentintelligence.repository;

import com.aiassistant.documentintelligence.entity.Conversation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConversationRepository
        extends JpaRepository<Conversation, Long> {

    // Retrieve conversations with recently updated ones first
    List<Conversation> findAllByOrderByUpdatedAtDesc();

}
