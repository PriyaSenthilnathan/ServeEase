
package com.example.serveease.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalTime;

@Document(collection = "provider_availability")
@CompoundIndex(
    name = "provider_day_unique",
    def = "{'providerId': 1, 'dayOfWeek': 1}",
    unique = true
)
public class ProviderAvailability {

    @Id
    private String id;

    private String providerId;

    private String userId;

    private String dayOfWeek;

    private LocalTime startTime;

    private LocalTime endTime;

    private int slotDurationMinutes;

    private boolean active;

    public ProviderAvailability() {
    }

    public ProviderAvailability(
            String providerId,
            String userId,
            String dayOfWeek,
            LocalTime startTime,
            LocalTime endTime,
            int slotDurationMinutes) {

        this.providerId = providerId;
        this.userId = userId;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.slotDurationMinutes = slotDurationMinutes;
        this.active = true;
    }

    public String getId() {
        return id;
    }

    public String getProviderId() {
        return providerId;
    }

    public String getUserId() {
        return userId;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public int getSlotDurationMinutes() {
        return slotDurationMinutes;
    }

    public boolean isActive() {
        return active;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setProviderId(String providerId) {
        this.providerId = providerId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public void setSlotDurationMinutes(int slotDurationMinutes) {
        this.slotDurationMinutes = slotDurationMinutes;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
