
package com.example.serveease.repository;

import com.example.serveease.model.ProviderAvailability;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ProviderAvailabilityRepository
        extends MongoRepository<ProviderAvailability, String> {

    Optional<ProviderAvailability> findByProviderIdAndDayOfWeek(
            String providerId,
            String dayOfWeek
    );

    List<ProviderAvailability> findByUserId(String userId);

    Optional<ProviderAvailability> findByUserIdAndDayOfWeek(
            String userId,
            String dayOfWeek
    );

    void deleteByUserIdAndDayOfWeek(
            String userId,
            String dayOfWeek
    );
}
