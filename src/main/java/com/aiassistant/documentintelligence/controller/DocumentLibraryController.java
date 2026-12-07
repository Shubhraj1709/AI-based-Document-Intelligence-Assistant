
package com.aiassistant.documentintelligence.controller;

import com.aiassistant.documentintelligence.service.DocumentLibraryService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "*")
public class DocumentLibraryController {

    private final DocumentLibraryService documentLibraryService;

    public DocumentLibraryController(
            DocumentLibraryService documentLibraryService) {

        this.documentLibraryService = documentLibraryService;
    }

    @GetMapping("/library")
    public List<Map<String, Object>> getDocuments() {

        return documentLibraryService.getAllDocuments();
    }

    @GetMapping("/statistics")
    public Map<String, Object> getStatistics() {

        return documentLibraryService.getStatistics();
    }

    // Delete document using its unique ID
    @DeleteMapping("/{documentId}")
    public ResponseEntity<Map<String, Object>> deleteDocument(
            @PathVariable String documentId) {

        int deletedChunks =
                documentLibraryService.deleteDocument(documentId);

        if (deletedChunks == 0) {

            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of(
                "message", "Document deleted successfully",
                "documentId", documentId,
                "deletedChunks", deletedChunks
        ));
    }
}
