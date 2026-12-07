package com.aiassistant.documentintelligence.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TextChunkingService {

    @Value("${app.chunking.chunk-size:1000}")
    private int chunkSize;

    @Value("${app.chunking.chunk-overlap:200}")
    private int chunkOverlap;

    public List<String> splitText(String text) {

        if (text == null || text.isBlank()) {
            return List.of();
        }

        if (chunkSize <= 0 || chunkOverlap < 0
                || chunkOverlap >= chunkSize) {
            throw new IllegalStateException(
                    "Invalid chunk size or overlap configuration"
            );
        }

        List<String> chunks = new ArrayList<>();

        int start = 0;

        while (start < text.length()) {

            int end = Math.min(start + chunkSize, text.length());

            String chunk = text.substring(start, end).trim();

            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }

            if (end == text.length()) {
                break;
            }

            start = end - chunkOverlap;
        }

        return chunks;
    }
}