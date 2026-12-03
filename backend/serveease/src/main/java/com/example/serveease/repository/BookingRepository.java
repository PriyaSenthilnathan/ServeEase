
package com.example.serveease.repository;

import com.example.serveease.model.Booking;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface BookingRepository
        extends MongoRepository<Booking, String> {

    List<Booking> findByCustomerIdOrderByCreatedAtDesc(
            String customerId);

    List<Booking> findByProviderUserIdOrderByCreatedAtDesc(
            String providerUserId);
}

