
package com.example.serveease.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalTime;

@Document(collection = "slot_reservations")
public class SlotReservation {

    @Id
    private String id;

    private String bookingId;
    private String providerId;
    private LocalDate bookingDate;
    private LocalTime startTime;

    public SlotReservation() {
    }

    public SlotReservation(
            String id,
            String providerId,
            LocalDate bookingDate,
            LocalTime startTime) {

        this.id = id;
        this.providerId = providerId;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
    }

    public String getId() {
        return id;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getProviderId() {
        return providerId;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }
}

