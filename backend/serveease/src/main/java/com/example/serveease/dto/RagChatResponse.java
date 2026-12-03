package com.example.serveease.dto;

import java.util.List;

public record RagChatResponse(
        String answer,
        List<SourceResponse> sources
) {
}