package com.aiassistant.documentintelligence.controller;

import com.aiassistant.documentintelligence.service.DocumentStorageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "*")
public class DocumentStoreController {

    private final DocumentStorageService documentStorageService;

    public DocumentStoreController(
            DocumentStorageService documentStorageService) {
        this.documentStorageService = documentStorageService;
    }

    @PostMapping("/store")
    public ResponseEntity<Map<String, Object>> storeDocument(
            @RequestParam("file") MultipartFile file) throws IOException {

        int totalChunks = documentStorageService.storePdf(file);

        return ResponseEntity.ok(Map.of(
                "message", "PDF successfully stored in vector database",
                "filename", file.getOriginalFilename(),
                "totalChunksStored", totalChunks
        ));
    }
}