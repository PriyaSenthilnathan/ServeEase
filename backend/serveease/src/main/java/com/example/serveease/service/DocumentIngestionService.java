
package com.example.serveease.service;

import com.example.serveease.dto.KnowledgeDocumentResponse;
import com.example.serveease.model.DocumentChunk;
import com.example.serveease.model.KnowledgeDocument;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentIngestionService {

    private final MongoTemplate mongoTemplate;
    private final GeminiEmbeddingService embeddingService;

    @Value("${rag.chunk.size}")
    private int chunkSize;

    @Value("${rag.chunk.overlap}")
    private int chunkOverlap;

    public DocumentIngestionService(
            MongoTemplate mongoTemplate,
            GeminiEmbeddingService embeddingService) {

        this.mongoTemplate = mongoTemplate;
        this.embeddingService = embeddingService;
    }

    public KnowledgeDocumentResponse uploadDocument(
            MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select a document"
            );
        }

        String fileName = file.getOriginalFilename();

        if (fileName == null || fileName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid file name"
            );
        }

        String lowerName = fileName.toLowerCase();

        if (!(lowerName.endsWith(".pdf")
                || lowerName.endsWith(".docx")
                || lowerName.endsWith(".txt"))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only PDF, DOCX and TXT files are supported"
            );
        }

        try {

            System.out.println("Starting document upload: " + fileName);

            // Step 1: Extract document text
            String extractedText = extractText(file, lowerName);

            if (extractedText == null || extractedText.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No readable text found in the document"
                );
            }

            System.out.println(
                    "Text extraction successful. Characters: "
                            + extractedText.length()
            );

            // Step 2: Split extracted text into chunks
            List<String> chunks = splitIntoChunks(extractedText);

            if (chunks.isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No valid text chunks generated"
                );
            }

            System.out.println(
                    "Document split into " + chunks.size() + " chunks"
            );

            String documentId = UUID.randomUUID().toString();
            Instant now = Instant.now();

            List<DocumentChunk> savedChunks = new ArrayList<>();

            // Step 3: Generate Gemini embeddings
            for (int i = 0; i < chunks.size(); i++) {

                System.out.println(
                        "Generating embedding for chunk " + (i + 1)
                                + " of " + chunks.size()
                );

                String chunkText = chunks.get(i);

                List<Double> embedding =
                        embeddingService.generateDocumentEmbedding(
                                chunkText,
                                fileName
                        );

                DocumentChunk chunk = new DocumentChunk(
                        UUID.randomUUID().toString(),
                        documentId,
                        fileName,
                        i,
                        chunkText,
                        embedding,
                        now
                );

                savedChunks.add(chunk);
            }

            System.out.println("All embeddings generated successfully");

            // Step 4: Save chunks to MongoDB
            mongoTemplate.insert(savedChunks, DocumentChunk.class);

            System.out.println("Document chunks saved to MongoDB");

            // Step 5: Save document metadata
            KnowledgeDocument metadata = new KnowledgeDocument(
                    documentId,
                    fileName,
                    file.getContentType(),
                    savedChunks.size(),
                    now
            );

            mongoTemplate.insert(metadata);

            System.out.println("Document metadata saved successfully");

            return new KnowledgeDocumentResponse(
                    metadata.getId(),
                    metadata.getFileName(),
                    metadata.getContentType(),
                    metadata.getChunkCount(),
                    metadata.getUploadedAt()
            );

        } catch (IOException e) {

            System.err.println("Document reading error:");
            e.printStackTrace();

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to read the uploaded document",
                    e
            );

        } catch (ResponseStatusException e) {

            // Preserve the original HTTP status and message.
            throw e;

        } catch (Exception e) {

            System.err.println("Document processing error:");
            e.printStackTrace();

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Document processing failed",
                    e
            );
        }
    }

    private String extractText(
            MultipartFile file,
            String lowerName) throws IOException {

        if (lowerName.endsWith(".txt")) {

            return new String(
                    file.getBytes(),
                    java.nio.charset.StandardCharsets.UTF_8
            );
        }

        if (lowerName.endsWith(".pdf")) {

            try (PDDocument document =
                         Loader.loadPDF(file.getBytes())) {

                PDFTextStripper stripper = new PDFTextStripper();

                return stripper.getText(document);
            }
        }

        if (lowerName.endsWith(".docx")) {

            try (XWPFDocument document = new XWPFDocument(
                    new ByteArrayInputStream(file.getBytes()))) {

                StringBuilder text = new StringBuilder();

                document.getParagraphs().forEach(paragraph ->
                        text.append(paragraph.getText()).append("\n")
                );

                return text.toString();
            }
        }

        return "";
    }

    private List<String> splitIntoChunks(String text) {

        if (chunkSize <= 0 || chunkOverlap < 0
                || chunkOverlap >= chunkSize) {

            throw new IllegalStateException(
                    "Invalid chunk size or overlap configuration"
            );
        }

        List<String> chunks = new ArrayList<>();

        String cleanedText = text
                .replaceAll("\\s+", " ")
                .trim();

        int start = 0;

        while (start < cleanedText.length()) {

            int end = Math.min(
                    start + chunkSize,
                    cleanedText.length()
            );

            String chunk = cleanedText
                    .substring(start, end)
                    .trim();

            if (!chunk.isBlank()) {
                chunks.add(chunk);
            }

            if (end == cleanedText.length()) {
                break;
            }

            start = end - chunkOverlap;
        }

        return chunks;
    }

    public List<KnowledgeDocumentResponse> getAllDocuments() {

        return mongoTemplate.findAll(KnowledgeDocument.class)
                .stream()
                .map(document -> new KnowledgeDocumentResponse(
                        document.getId(),
                        document.getFileName(),
                        document.getContentType(),
                        document.getChunkCount(),
                        document.getUploadedAt()
                ))
                .toList();
    }

    public void deleteDocument(String id) {

        KnowledgeDocument document = mongoTemplate.findById(
                id,
                KnowledgeDocument.class
        );

        if (document == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Document not found"
            );
        }

        Query query = new Query(
                Criteria.where("documentId").is(id)
        );

        mongoTemplate.remove(query, DocumentChunk.class);

        mongoTemplate.remove(
                Query.query(Criteria.where("_id").is(id)),
                KnowledgeDocument.class
        );
    }
}
