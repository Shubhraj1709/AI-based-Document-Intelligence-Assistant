package com.aiassistant.documentintelligence.dto;

import jakarta.validation.constraints.NotBlank;

public record RagChatRequest(

        @NotBlank(message = "Question cannot be empty")
        String question,

        Long conversationId

) {
}