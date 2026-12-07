package com.aiassistant.documentintelligence.controller;

import com.aiassistant.documentintelligence.service.EmbeddingService;
import com.aiassistant.documentintelligence.service.PdfExtractionService;
import com.aiassistant.documentintelligence.service.TextChunkingService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final PdfExtractionService pdfExtractionService;
    private final TextChunkingService textChunkingService;
    private final EmbeddingService embeddingService;

    public DocumentController(
            PdfExtractionService pdfExtractionService,
            TextChunkingService textChunkingService,
            EmbeddingService embeddingService) {

        this.pdfExtractionService = pdfExtractionService;
        this.textChunkingService = textChunkingService;
        this.embeddingService = embeddingService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadPdf(
            @RequestParam("file") MultipartFile file) {

        try {
            validatePdf(file);

            String extractedText =
                    pdfExtractionService.extractText(file);

            return ResponseEntity.ok(Map.of(
                    "filename", file.getOriginalFilename(),
                    "extractedText", extractedText,
                    "message", "PDF text extracted successfully"
            ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));

        } catch (IOException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Unable to read PDF"));
        }
    }

    @PostMapping("/chunks")
    public ResponseEntity<?> uploadAndChunkPdf(
            @RequestParam("file") MultipartFile file) {

        try {
            validatePdf(file);

            String extractedText =
                    pdfExtractionService.extractText(file);

            List<String> chunks =
                    textChunkingService.splitText(extractedText);

            return ResponseEntity.ok(Map.of(
                    "filename", file.getOriginalFilename(),
                    "totalChunks", chunks.size(),
                    "chunkSize", 1000,
                    "chunkOverlap", 200,
                    "chunks", chunks,
                    "message", "PDF chunking completed successfully"
            ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));

        } catch (IOException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Unable to process PDF"));
        }
    }

    private void validatePdf(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please upload a PDF file"
            );
        }

        String filename = file.getOriginalFilename();

        if (filename == null ||
                !filename.toLowerCase(Locale.ROOT).endsWith(".pdf")) {

            throw new IllegalArgumentException(
                    "Only PDF files are allowed"
            );
        }
    }
    
    @PostMapping("/embeddings")
    public ResponseEntity<?> generateEmbeddings(
            @RequestParam("file") MultipartFile file) {

        try {
            validatePdf(file);

            // Step 1: Extract PDF text
            String extractedText =
                    pdfExtractionService.extractText(file);

            // Step 2: Generate text chunks
            List<String> chunks =
                    textChunkingService.splitText(extractedText);

            if (chunks.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "No readable text found in PDF"));
            }

            // Step 3: Generate embeddings
            List<float[]> vectors =
                    embeddingService.generateEmbeddings(chunks);

            // Step 4: Prepare response
            List<Map<String, Object>> results =
                    new java.util.ArrayList<>();

            for (int i = 0; i < chunks.size(); i++) {

                float[] vector = vectors.get(i);

                List<Float> preview =
                        java.util.stream.IntStream.range(
                                0, Math.min(8, vector.length))
                                .mapToObj(index -> vector[index])
                                .toList();

                results.add(Map.of(
                        "chunkIndex", i + 1,
                        "chunkPreview",
                        chunks.get(i).substring(
                                0, Math.min(100, chunks.get(i).length())),
                        "vectorDimensions", vector.length,
                        "vectorPreview", preview
                ));
            }

            return ResponseEntity.ok(Map.of(
                    "filename", file.getOriginalFilename(),
                    "totalChunks", chunks.size(),
                    "totalEmbeddings", vectors.size(),
                    "embeddings", results,
                    "message", "Embeddings generated successfully"
            ));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));

        } catch (IOException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Unable to process PDF"));
        }
    }
}