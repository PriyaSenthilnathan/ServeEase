package com.example.serveease.dto;

public record SourceResponse(
        String fileName,
        int chunkIndex,
        double score
) {
}