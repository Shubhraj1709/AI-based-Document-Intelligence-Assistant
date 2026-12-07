
package com.aiassistant.documentintelligence.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DocumentLibraryService {

    private final JdbcTemplate jdbcTemplate;

    public DocumentLibraryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> getAllDocuments() {

        String sql = """
            SELECT
                metadata::jsonb ->> 'documentId' AS document_id,
                metadata::jsonb ->> 'filename' AS filename,
                COUNT(*) AS total_chunks
            FROM vector_store
            WHERE metadata::jsonb ? 'filename'
              AND metadata::jsonb ? 'documentId'
            GROUP BY
                metadata::jsonb ->> 'documentId',
                metadata::jsonb ->> 'filename'
            ORDER BY filename
            """;

        return jdbcTemplate.query(sql, rs -> {

            List<Map<String, Object>> documents = new ArrayList<>();

            while (rs.next()) {

                Map<String, Object> document = new LinkedHashMap<>();

                document.put("documentId", rs.getString("document_id"));
                document.put("filename", rs.getString("filename"));
                document.put("totalChunks", rs.getLong("total_chunks"));

                documents.add(document);
            }

            return documents;
        });
    }

    public Map<String, Object> getStatistics() {

        String sql = """
            SELECT
                COUNT(DISTINCT metadata::jsonb ->> 'documentId')
                    AS total_documents,
                COUNT(*) AS total_chunks
            FROM vector_store
            WHERE metadata::jsonb ? 'documentId'
            """;

        return jdbcTemplate.queryForMap(sql);
    }

    // Delete a document and all its chunks using documentId
    public int deleteDocument(String documentId) {

        String sql = """
            DELETE FROM vector_store
            WHERE metadata::jsonb ->> 'documentId' = ?
            """;

        return jdbcTemplate.update(sql, documentId);
    }
}
