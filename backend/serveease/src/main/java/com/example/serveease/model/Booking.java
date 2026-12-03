
package com.example.serveease.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Document(collection = "bookings")
public class Booking {

    @Id
    private String id;

    private String customerId;
    private String customerName;
    private String providerId;
    private String providerUserId;
    private String providerName;

    private String serviceName;

    private LocalDate bookingDate;
    private LocalTime startTime;
    private LocalTime endTime;

    private String status;
    private LocalDateTime createdAt;

    public Booking() {
    }

    public Booking(
            String customerId,
            String customerName,
            String providerId,
            String providerUserId,
            String providerName,
            String serviceName,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime) {

        this.customerId = customerId;
        this.customerName = customerName;
        this.providerId = providerId;
        this.providerUserId = providerUserId;
        this.providerName = providerName;
        this.serviceName = serviceName;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = "CONFIRMED";
        this.createdAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getProviderId() {
        return providerId;
    }

    public String getProviderUserId() {
        return providerUserId;
    }

    public String getProviderName() {
        return providerName;
    }

    public String getServiceName() {
        return serviceName;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

