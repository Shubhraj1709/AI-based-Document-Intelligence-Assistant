package com.aiassistant.documentintelligence.controller;

import com.aiassistant.documentintelligence.service.DocumentSearchService;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "*")
public class DocumentSearchController {

    private final DocumentSearchService documentSearchService;

    public DocumentSearchController(
            DocumentSearchService documentSearchService) {
        this.documentSearchService = documentSearchService;
    }

    @GetMapping("/search")
    public List<Map<String, Object>> search(
            @RequestParam String query) {

        List<Document> results =
                documentSearchService.search(query);

        return results.stream()
                .map(document -> Map.<String, Object>of(
                        "content", document.getText(),
                        "metadata", document.getMetadata()
                ))
                .toList();
    }
}