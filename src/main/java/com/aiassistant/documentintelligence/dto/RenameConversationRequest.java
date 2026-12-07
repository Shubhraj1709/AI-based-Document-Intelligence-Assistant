package com.aiassistant.documentintelligence.dto;

import jakarta.validation.constraints.NotBlank;

public record RenameConversationRequest(

        @NotBlank(message = "Title cannot be empty")
        String title

) {
}