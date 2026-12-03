
package com.example.serveease.service;

import com.example.serveease.model.Category;
import com.example.serveease.repository.CategoryRepository;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService implements ApplicationRunner {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(ApplicationArguments args) {

        List<Category> categories = List.of(
            new Category("Plumbing",
                    "Plumbing installation and repair services"),

            new Category("Electrical",
                    "Electrical installation and repair services"),

            new Category("Painting",
                    "Interior and exterior painting services"),

            new Category("Cleaning",
                    "Home and residential cleaning services"),

            new Category("AC Repair",
                    "Air conditioner maintenance and repair"),

            new Category("Appliance Repair",
                    "Home appliance maintenance and repair")
        );

        for (Category category : categories) {

            if (!categoryRepository.existsByNameIgnoreCase(
                    category.getName())) {

                categoryRepository.save(category);
            }
        }
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }
}
