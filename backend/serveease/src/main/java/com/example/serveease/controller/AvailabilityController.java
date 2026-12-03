
package com.example.serveease.controller;

import com.example.serveease.dto.AvailabilityRequest;
import com.example.serveease.dto.AvailableSlotsResponse;

import com.example.serveease.model.ProviderAvailability;
import com.example.serveease.service.AvailabilityService;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/providers")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    public AvailabilityController(
            AvailabilityService availabilityService) {

        this.availabilityService = availabilityService;
    }

    // Create or update availability for a weekday

    @PutMapping("/availability")
    public ResponseEntity<ProviderAvailability> saveAvailability(
            Authentication authentication,
            @Valid @RequestBody AvailabilityRequest request) {

        ProviderAvailability result =
                availabilityService.saveAvailability(
                        authentication.getName(), request);

        return ResponseEntity.ok(result);
    }

    // Get logged-in provider's weekly availability

    @GetMapping("/availability/me")
    public ResponseEntity<List<ProviderAvailability>> getMyAvailability(
            Authentication authentication) {

        return ResponseEntity.ok(
                availabilityService.getMyAvailability(
                        authentication.getName()));
    }

    // Disable availability for a weekday

    @DeleteMapping("/availability/{dayOfWeek}")
    public ResponseEntity<String> disableAvailability(
            Authentication authentication,
            @PathVariable String dayOfWeek) {

        availabilityService.disableAvailability(
                authentication.getName(), dayOfWeek);

        return ResponseEntity.ok(
                "Availability disabled for " + dayOfWeek);
    }

    // Public endpoint to retrieve slots for a provider and date

    @GetMapping("/{providerId}/slots")
    public ResponseEntity<AvailableSlotsResponse> getAvailableSlots(
            @PathVariable String providerId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        return ResponseEntity.ok(
                availabilityService.getAvailableSlots(
                        providerId, date));
    }
}
