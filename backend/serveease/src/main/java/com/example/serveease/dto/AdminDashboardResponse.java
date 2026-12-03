package com.example.serveease.dto;

public record AdminDashboardResponse(
        long totalUsers,
        long totalProviders,
        long activeProviders,
        long inactiveProviders,
        long totalCategories,
        long totalBookings,
        long confirmedBookings,
        long cancelledBookings,
        long totalDocuments
) {
}