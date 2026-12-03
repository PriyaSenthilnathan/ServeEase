
package com.example.serveease.service;


import tools.jackson.databind.JsonNode;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class GeminiEmbeddingService {

    private final RestClient restClient = RestClient.create();

    private static final String EMBEDDING_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-embedding-2:embedContent";

    private static final int DIMENSIONS = 768;

    @Value("${rag.gemini.api-key}")
    private String apiKey;

    public List<Double> generateDocumentEmbedding(
            String text, String fileName) {

        String input = "title: " + fileName
                + " | text: " + text;

        return generateEmbedding(input);
    }

    public List<Double> generateQueryEmbedding(String question) {

        String input = "task: search result | query: " + question;

        return generateEmbedding(input);
    }

    private List<Double> generateEmbedding(String text) {

        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Gemini API key is not configured"
            );
        }

        try {

            JsonNode response = restClient.post()
                    .uri(EMBEDDING_URL)
                    .header("x-goog-api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "content", Map.of(
                                    "parts", List.of(
                                            Map.of("text", text)
                                    )
                            ),
                            "output_dimensionality", DIMENSIONS
                    ))
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Gemini returned an empty response"
                );
            }

            JsonNode values = response
                    .path("embedding")
                    .path("values");

            if (!values.isArray()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Gemini response does not contain embedding values"
                );
            }

            List<Double> embedding = new ArrayList<>();

            for (JsonNode value : values) {

                if (!value.isNumber()) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_GATEWAY,
                            "Gemini returned an invalid embedding value"
                    );
                }

                embedding.add(value.asDouble());
            }

            if (embedding.size() != DIMENSIONS) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Expected " + DIMENSIONS
                                + " dimensions but received "
                                + embedding.size()
                );
            }

            return embedding;

        } catch (RestClientResponseException e) {

            System.err.println(
                    "Gemini API HTTP error: "
                            + e.getStatusCode().value()
            );

            System.err.println(
                    "Gemini API response: "
                            + e.getResponseBodyAsString()
            );

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Gemini API request failed with HTTP "
                            + e.getStatusCode().value(),
                    e
            );

        } catch (RestClientException e) {

            System.err.println(
                    "Gemini connection error: " + e.getMessage()
            );

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to connect to Gemini API",
                    e
            );
        }
    }
}
