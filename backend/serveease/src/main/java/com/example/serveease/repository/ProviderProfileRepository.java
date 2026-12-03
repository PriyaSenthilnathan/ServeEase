package com.example.serveease.repository;

import com.example.serveease.model.ProviderProfile;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ProviderProfileRepository
        extends MongoRepository<ProviderProfile, String> {

    Optional<ProviderProfile> findByUserId(String userId);

    boolean existsByUserId(String userId);

    List<ProviderProfile> findByActiveTrue();

    List<ProviderProfile> findByCategoryIdAndActiveTrue(
            String categoryId
    );
}