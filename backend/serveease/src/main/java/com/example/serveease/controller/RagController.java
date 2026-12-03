package com.example.serveease.controller;

import com.example.serveease.dto.KnowledgeDocumentResponse;
import com.example.serveease.dto.RagChatRequest;
import com.example.serveease.dto.RagChatResponse;
import com.example.serveease.service.DocumentIngestionService;
import com.example.serveease.service.RagService;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final DocumentIngestionService ingestionService;
    private final RagService ragService;

    public RagController(
            DocumentIngestionService ingestionService,
            RagService ragService) {

        this.ingestionService = ingestionService;
        this.ragService = ragService;
    }

    @PostMapping(
            value = "/documents",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public KnowledgeDocumentResponse uploadDocument(
            @RequestParam("file") MultipartFile file) {

        return ingestionService.uploadDocument(file);
    }

    @GetMapping("/documents")
    public List<KnowledgeDocumentResponse> getDocuments() {

        return ingestionService.getAllDocuments();
    }

    @DeleteMapping("/documents/{id}")
    public Map<String, String> deleteDocument(
            @PathVariable String id) {

        ingestionService.deleteDocument(id);

        return Map.of(
                "message",
                "Document deleted successfully"
        );
    }

    @PostMapping("/chat")
    public RagChatResponse chat(
            @Valid @RequestBody RagChatRequest request) {

        return ragService.askQuestion(request.question());
    }
}