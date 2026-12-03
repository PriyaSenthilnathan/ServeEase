
package com.example.serveease.dto;

import java.time.LocalDate;
import java.util.List;

public class AvailableSlotsResponse {

    private String providerId;

    private LocalDate date;

    private String dayOfWeek;

    private List<String> availableSlots;

    public AvailableSlotsResponse(
            String providerId,
            LocalDate date,
            String dayOfWeek,
            List<String> availableSlots) {

        this.providerId = providerId;
        this.date = date;
        this.dayOfWeek = dayOfWeek;
        this.availableSlots = availableSlots;
    }

    public String getProviderId() {
        return providerId;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public List<String> getAvailableSlots() {
        return availableSlots;
    }
}
