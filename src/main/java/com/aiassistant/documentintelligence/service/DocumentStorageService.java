package com.aiassistant.documentintelligence.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DocumentStorageService {

    private final PdfExtractionService pdfExtractionService;
    private final TextChunkingService textChunkingService;
    private final VectorStore vectorStore;

    public DocumentStorageService(
            PdfExtractionService pdfExtractionService,
            TextChunkingService textChunkingService,
            VectorStore vectorStore) {

        this.pdfExtractionService = pdfExtractionService;
        this.textChunkingService = textChunkingService;
        this.vectorStore = vectorStore;
    }

    public int storePdf(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("PDF file cannot be empty");
        }

        String filename = file.getOriginalFilename();

        if (filename == null ||
                !filename.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }

        // Step 1: Generate a unique ID for this uploaded PDF
        String documentId = UUID.randomUUID().toString();

        // Step 2: Extract PDF text
        String extractedText = pdfExtractionService.extractText(file);

        if (extractedText == null || extractedText.isBlank()) {
            throw new IllegalArgumentException(
                    "No readable text found in the PDF");
        }

        // Step 3: Split text into chunks
        List<String> chunks = textChunkingService.splitText(extractedText);

        // Step 4: Convert chunks into Spring AI Documents
        List<Document> documents = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {

            Map<String, Object> metadata = new HashMap<>();

            metadata.put("documentId", documentId);
            metadata.put("filename", filename);
            metadata.put("chunkIndex", i + 1);

            Document document = new Document(
                    chunks.get(i),
                    metadata
            );

            documents.add(document);
        }

        // Step 5: Store chunks and embeddings in PostgreSQL
        vectorStore.add(documents);

        return documents.size();
    }
}
