
package com.example.serveease.controller;

import com.example.serveease.dto.ProviderProfileRequest;
import com.example.serveease.model.ProviderProfile;
import com.example.serveease.service.ProviderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/providers")
public class ProviderController {

    private final ProviderService providerService;

    public ProviderController(ProviderService providerService) {
        this.providerService = providerService;
    }

    @GetMapping
    public ResponseEntity<List<ProviderProfile>> getProviders(
            @RequestParam(required = false) String categoryId) {

        return ResponseEntity.ok(
                providerService.getProviders(categoryId));
    }

    @PostMapping("/profile")
    public ResponseEntity<ProviderProfile> createProfile(
            Authentication authentication,
            @Valid @RequestBody ProviderProfileRequest request) {

        ProviderProfile profile = providerService.createProfile(
                authentication.getName(), request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(profile);
    }

    @GetMapping("/me")
    public ResponseEntity<ProviderProfile> getMyProfile(
            Authentication authentication) {

        return ResponseEntity.ok(
                providerService.getMyProfile(
                        authentication.getName()));
    }

    @PutMapping("/profile")
    public ResponseEntity<ProviderProfile> updateProfile(
            Authentication authentication,
            @Valid @RequestBody ProviderProfileRequest request) {

        return ResponseEntity.ok(
                providerService.updateProfile(
                        authentication.getName(), request));
    }
}
