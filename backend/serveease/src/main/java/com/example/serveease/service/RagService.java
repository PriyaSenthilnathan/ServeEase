
package com.example.serveease.service;

import com.example.serveease.dto.RagChatResponse;
import com.example.serveease.dto.SourceResponse;

import org.bson.Document;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RagService {

    private final MongoTemplate mongoTemplate;
    private final GeminiEmbeddingService embeddingService;
    private final GroqRagService groqRagService;

    @Value("${rag.retrieval.top-k}")
    private int topK;

    @Value("${rag.retrieval.threshold}")
    private double threshold;

    private static final String NOT_FOUND =
            "I couldn't find this information in the indexed ServeEase documents.";

    public RagService(
            MongoTemplate mongoTemplate,
            GeminiEmbeddingService embeddingService,
            GroqRagService groqRagService) {

        this.mongoTemplate = mongoTemplate;
        this.embeddingService = embeddingService;
        this.groqRagService = groqRagService;
    }

    public RagChatResponse askQuestion(String question) {

        List<Double> queryEmbedding =
                embeddingService.generateQueryEmbedding(question);

        Document vectorSearch = new Document()
                .append("index", "serveease_vector_index")
                .append("path", "embedding")
                .append("queryVector", queryEmbedding)
                .append("numCandidates", Math.max(50, topK * 10))
                .append("limit", topK);

        Document project = new Document()
                .append("_id", 0)
                .append("fileName", 1)
                .append("chunkIndex", 1)
                .append("text", 1)
                .append("score",
                        new Document("$meta", "vectorSearchScore"));

        List<Document> pipeline = List.of(
                new Document("$vectorSearch", vectorSearch),
                new Document("$project", project)
        );

        List<Document> results = mongoTemplate
                .getCollection("document_chunks")
                .aggregate(pipeline)
                .into(new ArrayList<>());

        StringBuilder context = new StringBuilder();

        List<SourceResponse> sources = new ArrayList<>();

        for (Document result : results) {

            Number scoreNumber = result.get("score", Number.class);

            if (scoreNumber == null) {
                continue;
            }

            double score = scoreNumber.doubleValue();

            if (score < threshold) {
                continue;
            }

            String fileName = result.getString("fileName");
            String text = result.getString("text");
            Integer chunkIndex = result.getInteger("chunkIndex");

            if (text == null || text.isBlank()) {
                continue;
            }

            context.append("\nSource: ")
                    .append(fileName)
                    .append("\n")
                    .append(text)
                    .append("\n");

            sources.add(new SourceResponse(
                    fileName,
                    chunkIndex == null ? 0 : chunkIndex,
                    score
            ));
        }

        if (sources.isEmpty()) {
            return new RagChatResponse(
                    NOT_FOUND,
                    List.of()
            );
        }

        String answer = groqRagService.generateAnswer(
                question,
                context.toString()
        );

        return new RagChatResponse(answer, sources);
    }
}
