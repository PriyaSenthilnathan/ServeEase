package com.example.serveease.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "document_chunks")
public class DocumentChunk {

    @Id
    private String id;

    private String documentId;
    private String fileName;
    private int chunkIndex;
    private String text;
    private List<Double> embedding;
    private Instant createdAt;

    public DocumentChunk() {
    }

    public DocumentChunk(String id, String documentId,
                         String fileName, int chunkIndex,
                         String text, List<Double> embedding,
                         Instant createdAt) {
        this.id = id;
        this.documentId = documentId;
        this.fileName = fileName;
        this.chunkIndex = chunkIndex;
        this.text = text;
        this.embedding = embedding;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getDocumentId() {
        return documentId;
    }

    public String getFileName() {
        return fileName;
    }

    public int getChunkIndex() {
        return chunkIndex;
    }

    public String getText() {
        return text;
    }

    public List<Double> getEmbedding() {
        return embedding;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}