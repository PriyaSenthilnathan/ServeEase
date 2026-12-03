
package com.example.serveease.controller;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final MongoTemplate mongoTemplate;

    public HealthController(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @GetMapping
    public String checkBackend() {
        return "ServeEase Backend is running!";
    }

    @GetMapping("/database")
    public String checkDatabase() {
        mongoTemplate.executeCommand(new Document("ping", 1));
        return "MongoDB Atlas connected successfully!";
    }
}
