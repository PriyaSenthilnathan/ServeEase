
package com.example.serveease.controller;

import com.example.serveease.dto.BookingRequest;
import com.example.serveease.model.Booking;
import com.example.serveease.service.BookingService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // Customer creates a booking

    @PostMapping
    public ResponseEntity<Booking> createBooking(
            Authentication authentication,
            @Valid @RequestBody BookingRequest request) {

        return ResponseEntity.ok(
                bookingService.createBooking(
                        authentication.getName(), request));
    }

    // Customer views their bookings

    @GetMapping("/my")
    public ResponseEntity<List<Booking>> getMyBookings(
            Authentication authentication) {

        return ResponseEntity.ok(
                bookingService.getCustomerBookings(
                        authentication.getName()));
    }

    // Provider views received bookings

    @GetMapping("/provider")
    public ResponseEntity<List<Booking>> getProviderBookings(
            Authentication authentication) {

        return ResponseEntity.ok(
                bookingService.getProviderBookings(
                        authentication.getName()));
    }

    // Customer or assigned provider cancels a booking

    @PutMapping("/{bookingId}/cancel")
    public ResponseEntity<Booking> cancelBooking(
            Authentication authentication,
            @PathVariable String bookingId) {

        return ResponseEntity.ok(
                bookingService.cancelBooking(
                        authentication.getName(),
                        bookingId));
    }
}
