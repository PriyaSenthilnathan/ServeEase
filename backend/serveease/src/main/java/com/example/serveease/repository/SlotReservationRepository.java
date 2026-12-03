
package com.example.serveease.repository;

import com.example.serveease.model.SlotReservation;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface SlotReservationRepository
        extends MongoRepository<SlotReservation, String> {
}

