package com.example.serveease.service;

import com.example.serveease.dto.AdminDashboardResponse;
import com.example.serveease.dto.AdminProviderResponse;
import com.example.serveease.dto.CategoryRequest;
import com.example.serveease.dto.UserResponse;

import com.example.serveease.model.Booking;
import com.example.serveease.model.Category;
import com.example.serveease.model.ProviderProfile;
import com.example.serveease.model.User;

import com.example.serveease.repository.BookingRepository;
import com.example.serveease.repository.CategoryRepository;
import com.example.serveease.repository.ProviderProfileRepository;
import com.example.serveease.repository.SlotReservationRepository;
import com.example.serveease.repository.UserRepository;

import com.example.serveease.dto.KnowledgeDocumentResponse;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final ProviderProfileRepository providerRepository;
    private final CategoryRepository categoryRepository;
    private final BookingRepository bookingRepository;
    private final SlotReservationRepository reservationRepository;
    private final DocumentIngestionService ingestionService;

    public AdminService(
            UserRepository userRepository,
            ProviderProfileRepository providerRepository,
            CategoryRepository categoryRepository,
            BookingRepository bookingRepository,
            SlotReservationRepository reservationRepository,
            DocumentIngestionService ingestionService) {

        this.userRepository = userRepository;
        this.providerRepository = providerRepository;
        this.categoryRepository = categoryRepository;
        this.bookingRepository = bookingRepository;
        this.reservationRepository = reservationRepository;
        this.ingestionService = ingestionService;
    }

    // ---------------- DASHBOARD ----------------

    public AdminDashboardResponse getDashboard() {

        List<User> users = userRepository.findAll();
        List<ProviderProfile> providers = providerRepository.findAll();
        List<Category> categories = categoryRepository.findAll();
        List<Booking> bookings = bookingRepository.findAll();

        long activeProviders = providers.stream()
                .filter(ProviderProfile::isActive)
                .count();

        long confirmedBookings = bookings.stream()
                .filter(b -> "CONFIRMED".equals(b.getStatus()))
                .count();

        long cancelledBookings = bookings.stream()
                .filter(b -> "CANCELLED".equals(b.getStatus()))
                .count();

        List<KnowledgeDocumentResponse> documents =
                ingestionService.getAllDocuments();

        return new AdminDashboardResponse(
                users.size(),
                providers.size(),
                activeProviders,
                providers.size() - activeProviders,
                categories.size(),
                bookings.size(),
                confirmedBookings,
                cancelledBookings,
                documents.size()
        );
    }

    // ---------------- USER MANAGEMENT ----------------

    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(user -> new UserResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getPhone(),
                        user.getRole()
                ))
                .toList();
    }

    // ---------------- PROVIDER MANAGEMENT ----------------

    public List<AdminProviderResponse> getAllProviders() {

        return providerRepository.findAll()
                .stream()
                .map(profile -> {

                    User user = userRepository.findById(
                            profile.getUserId()
                    ).orElse(null);

                    return new AdminProviderResponse(
                            profile.getId(),
                            profile.getUserId(),
                            user != null ? user.getName() : null,
                            user != null ? user.getEmail() : null,
                            user != null ? user.getPhone() : null,
                            profile.getBusinessName(),
                            profile.getCategoryId(),
                            profile.getDescription(),
                            profile.getExperienceYears(),
                            profile.isActive()
                    );
                })
                .toList();
    }

    public ProviderProfile updateProviderStatus(
            String providerId,
            boolean active) {

        ProviderProfile provider = providerRepository
                .findById(providerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Provider profile not found"
                ));

        provider.setActive(active);

        return providerRepository.save(provider);
    }

    // ---------------- CATEGORY MANAGEMENT ----------------

    public List<Category> getAllCategories() {

        return categoryRepository.findAll();
    }

    public Category createCategory(CategoryRequest request) {

        String name = request.name().trim();

        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category already exists"
            );
        }

        Category category = new Category(
                name,
                request.description().trim()
        );

        return categoryRepository.save(category);
    }

    public Category updateCategory(
            String categoryId,
            CategoryRequest request) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));

        String newName = request.name().trim();

        boolean duplicate = categoryRepository.findAll()
                .stream()
                .anyMatch(existing ->
                        !existing.getId().equals(categoryId)
                        && existing.getName().equalsIgnoreCase(newName)
                );

        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another category already uses this name"
            );
        }

        category.setName(newName);
        category.setDescription(request.description().trim());

        return categoryRepository.save(category);
    }

    public void deleteCategory(String categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));

        boolean categoryInUse = providerRepository.findAll()
                .stream()
                .anyMatch(provider ->
                        categoryId.equals(provider.getCategoryId())
                );

        if (categoryInUse) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete a category currently assigned to a provider"
            );
        }

        categoryRepository.delete(category);
    }

    // ---------------- BOOKING MANAGEMENT ----------------

    public List<Booking> getAllBookings() {

        return bookingRepository.findAll()
                .stream()
                .sorted((a, b) ->
                        b.getCreatedAt().compareTo(a.getCreatedAt())
                )
                .toList();
    }

    public Booking cancelBooking(String bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"
                ));

        if ("CANCELLED".equals(booking.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Booking is already cancelled"
            );
        }

        booking.setStatus("CANCELLED");

        Booking updatedBooking = bookingRepository.save(booking);

        String reservationId =
                booking.getProviderId() + "_"
                + booking.getBookingDate() + "_"
                + booking.getStartTime();

        reservationRepository.deleteById(reservationId);

        return updatedBooking;
    }

    // ---------------- RAG DOCUMENT MANAGEMENT ----------------

    public List<KnowledgeDocumentResponse> getAllDocuments() {

        return ingestionService.getAllDocuments();
    }

    public void deleteDocument(String documentId) {

        ingestionService.deleteDocument(documentId);
    }
}
