package com.example.serveease.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "knowledge_documents")
public class KnowledgeDocument {

    @Id
    private String id;

    private String fileName;
    private String contentType;
    private int chunkCount;
    private Instant uploadedAt;

    public KnowledgeDocument() {
    }

    public KnowledgeDocument(String id, String fileName,
                             String contentType, int chunkCount,
                             Instant uploadedAt) {
        this.id = id;
        this.fileName = fileName;
        this.contentType = contentType;
        this.chunkCount = chunkCount;
        this.uploadedAt = uploadedAt;
    }

    public String getId() {
        return id;
    }

    public String getFileName() {
        return fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public int getChunkCount() {
        return chunkCount;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public void setChunkCount(int chunkCount) {
        this.chunkCount = chunkCount;
    }

    public void setUploadedAt(Instant uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}