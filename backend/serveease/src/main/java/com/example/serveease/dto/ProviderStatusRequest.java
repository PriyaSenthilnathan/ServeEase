package com.example.serveease.dto;

import jakarta.validation.constraints.NotNull;

public record ProviderStatusRequest(
        @NotNull(message = "Active status is required")
        Boolean active
) {
}