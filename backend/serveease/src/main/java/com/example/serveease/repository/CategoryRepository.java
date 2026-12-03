
package com.example.serveease.repository;

import com.example.serveease.model.Category;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface CategoryRepository
        extends MongoRepository<Category, String> {

    boolean existsByNameIgnoreCase(String name);
}

