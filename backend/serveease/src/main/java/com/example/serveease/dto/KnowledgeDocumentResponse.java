package com.example.serveease.dto;

import java.time.Instant;

public record KnowledgeDocumentResponse(
        String id,
        String fileName,
        String contentType,
        int chunkCount,
        Instant uploadedAt
) {
}