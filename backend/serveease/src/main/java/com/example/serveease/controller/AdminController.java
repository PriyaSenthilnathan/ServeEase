package com.example.serveease.controller;

import com.example.serveease.dto.AdminDashboardResponse;
import com.example.serveease.dto.AdminProviderResponse;
import com.example.serveease.dto.CategoryRequest;
import com.example.serveease.dto.KnowledgeDocumentResponse;
import com.example.serveease.dto.ProviderStatusRequest;
import com.example.serveease.dto.UserResponse;

import com.example.serveease.model.Booking;
import com.example.serveease.model.Category;
import com.example.serveease.model.ProviderProfile;

import com.example.serveease.service.AdminService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // ---------------- DASHBOARD ----------------

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardResponse> getDashboard() {

        return ResponseEntity.ok(adminService.getDashboard());
    }

    // ---------------- USERS ----------------

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getUsers() {

        return ResponseEntity.ok(adminService.getAllUsers());
    }

    // ---------------- PROVIDERS ----------------

    @GetMapping("/providers")
    public ResponseEntity<List<AdminProviderResponse>> getProviders() {

        return ResponseEntity.ok(adminService.getAllProviders());
    }

    @PutMapping("/providers/{id}/status")
    public ResponseEntity<ProviderProfile> updateProviderStatus(
            @PathVariable String id,
            @Valid @RequestBody ProviderStatusRequest request) {

        return ResponseEntity.ok(
                adminService.updateProviderStatus(
                        id,
                        request.active()
                )
        );
    }

    // ---------------- CATEGORIES ----------------

    @GetMapping("/categories")
    public ResponseEntity<List<Category>> getCategories() {

        return ResponseEntity.ok(adminService.getAllCategories());
    }

    @PostMapping("/categories")
    public ResponseEntity<Category> createCategory(
            @Valid @RequestBody CategoryRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminService.createCategory(request));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<Category> updateCategory(
            @PathVariable String id,
            @Valid @RequestBody CategoryRequest request) {

        return ResponseEntity.ok(
                adminService.updateCategory(id, request)
        );
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Map<String, String>> deleteCategory(
            @PathVariable String id) {

        adminService.deleteCategory(id);

        return ResponseEntity.ok(Map.of(
                "message",
                "Category deleted successfully"
        ));
    }

    // ---------------- BOOKINGS ----------------

    @GetMapping("/bookings")
    public ResponseEntity<List<Booking>> getBookings() {

        return ResponseEntity.ok(adminService.getAllBookings());
    }

    @PutMapping("/bookings/{id}/cancel")
    public ResponseEntity<Booking> cancelBooking(
            @PathVariable String id) {

        return ResponseEntity.ok(
                adminService.cancelBooking(id)
        );
    }

    // ---------------- RAG DOCUMENTS ----------------

    @GetMapping("/documents")
    public ResponseEntity<List<KnowledgeDocumentResponse>> getDocuments() {

        return ResponseEntity.ok(adminService.getAllDocuments());
    }

    @DeleteMapping("/documents/{id}")
    public ResponseEntity<Map<String, String>> deleteDocument(
            @PathVariable String id) {

        adminService.deleteDocument(id);

        return ResponseEntity.ok(Map.of(
                "message",
                "Document deleted successfully"
        ));
    }
}
