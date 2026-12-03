package com.example.serveease.dto;

public record AdminProviderResponse(
        String id,
        String userId,
        String name,
        String email,
        String phone,
        String businessName,
        String categoryId,
        String description,
        int experienceYears,
        boolean active
) {
}