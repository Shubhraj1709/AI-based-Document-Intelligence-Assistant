package com.aiassistant.documentintelligence.dto;

import com.aiassistant.documentintelligence.entity.MessageRole;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record ChatMessageResponse(
        Long id,
        MessageRole role,
        String content,
        List<Map<String, Object>> sources,
        LocalDateTime createdAt
) {
}