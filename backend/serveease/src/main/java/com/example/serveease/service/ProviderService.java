
package com.example.serveease.service;

import com.example.serveease.dto.ProviderProfileRequest;
import com.example.serveease.model.Category;
import com.example.serveease.model.ProviderProfile;
import com.example.serveease.model.User;

import com.example.serveease.repository.CategoryRepository;
import com.example.serveease.repository.ProviderProfileRepository;
import com.example.serveease.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProviderService {

    private final ProviderProfileRepository providerRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public ProviderService(
            ProviderProfileRepository providerRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository) {

        this.providerRepository = providerRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    private User getProviderUser(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        if (!"PROVIDER".equals(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only providers can manage provider profiles");
        }

        return user;
    }

    private void validateCategory(String categoryId) {

        if (!categoryRepository.existsById(categoryId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid category ID");
        }
    }

    public ProviderProfile createProfile(
            String email,
            ProviderProfileRequest request) {

        User user = getProviderUser(email);

        if (providerRepository.existsByUserId(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Provider profile already exists");
        }

        validateCategory(request.getCategoryId());

        ProviderProfile profile = new ProviderProfile(
                user.getId(),
                request.getBusinessName().trim(),
                request.getCategoryId(),
                request.getDescription().trim(),
                request.getExperienceYears(),
                request.getServiceAreas()
        );

        return providerRepository.save(profile);
    }

    public ProviderProfile updateProfile(
            String email,
            ProviderProfileRequest request) {

        User user = getProviderUser(email);

        ProviderProfile profile = providerRepository
                .findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Provider profile not found"));

        validateCategory(request.getCategoryId());

        profile.setBusinessName(request.getBusinessName().trim());
        profile.setCategoryId(request.getCategoryId());
        profile.setDescription(request.getDescription().trim());
        profile.setExperienceYears(request.getExperienceYears());
        profile.setServiceAreas(request.getServiceAreas());

        return providerRepository.save(profile);
    }

    public ProviderProfile getMyProfile(String email) {

        User user = getProviderUser(email);

        return providerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Provider profile not found"));
    }

    public List<ProviderProfile> getProviders(String categoryId) {

        if (categoryId == null || categoryId.isBlank()) {
            return providerRepository.findByActiveTrue();
        }

        if (!categoryRepository.existsById(categoryId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid category ID");
        }

        return providerRepository
                .findByCategoryIdAndActiveTrue(categoryId);
    }
}

