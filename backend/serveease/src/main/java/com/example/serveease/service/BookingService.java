
package com.example.serveease.service;

import com.example.serveease.dto.BookingRequest;

import com.example.serveease.model.Booking;
import com.example.serveease.model.ProviderAvailability;
import com.example.serveease.model.ProviderProfile;
import com.example.serveease.model.SlotReservation;
import com.example.serveease.model.User;

import com.example.serveease.repository.BookingRepository;
import com.example.serveease.repository.ProviderAvailabilityRepository;
import com.example.serveease.repository.ProviderProfileRepository;
import com.example.serveease.repository.SlotReservationRepository;
import com.example.serveease.repository.UserRepository;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SlotReservationRepository reservationRepository;
    private final ProviderAvailabilityRepository availabilityRepository;
    private final ProviderProfileRepository providerRepository;
    private final UserRepository userRepository;

    public BookingService(
            BookingRepository bookingRepository,
            SlotReservationRepository reservationRepository,
            ProviderAvailabilityRepository availabilityRepository,
            ProviderProfileRepository providerRepository,
            UserRepository userRepository) {

        this.bookingRepository = bookingRepository;
        this.reservationRepository = reservationRepository;
        this.availabilityRepository = availabilityRepository;
        this.providerRepository = providerRepository;
        this.userRepository = userRepository;
    }

    private User getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));
    }

    public Booking createBooking(
            String email,
            BookingRequest request) {

        User customer = getUser(email);

        if (!"USER".equals(customer.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can create bookings");
        }

        LocalDate date = request.getBookingDate();
        LocalTime startTime = request.getStartTime();

        if (date == null || date.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Booking date must be today or in the future");
        }

        if (date.equals(LocalDate.now()) &&
                !startTime.isAfter(LocalTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select a future time slot");
        }

        ProviderProfile provider = providerRepository
                .findById(request.getProviderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Provider not found"));

        if (!provider.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Provider is inactive");
        }

        String day = date.getDayOfWeek().name();

        ProviderAvailability availability =
                availabilityRepository
                    .findByProviderIdAndDayOfWeek(
                            provider.getId(), day)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Provider is not available on this day"));

        if (!availability.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Provider availability is disabled");
        }

        int duration = availability.getSlotDurationMinutes();

        LocalTime endTime = startTime.plusMinutes(duration);

        if (startTime.isBefore(availability.getStartTime()) ||
                endTime.isAfter(availability.getEndTime())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Selected time is outside provider working hours");
        }

        long minutesFromStart = Duration.between(
                availability.getStartTime(),
                startTime).toMinutes();

        if (minutesFromStart < 0 ||
                minutesFromStart % duration != 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Selected time is not a valid booking slot");
        }

        String reservationId =
                provider.getId() + "_" + date + "_" + startTime;

        SlotReservation reservation = new SlotReservation(
                reservationId,
                provider.getId(),
                date,
                startTime
        );

        try {
            reservationRepository.insert(reservation);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This time slot has already been booked");
        }

        try {

            User providerUser = userRepository.findById(
                    provider.getUserId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Provider account not found"));

            Booking booking = new Booking(
                    customer.getId(),
                    customer.getName(),
                    provider.getId(),
                    provider.getUserId(),
                    provider.getBusinessName(),
                    request.getServiceName().trim(),
                    date,
                    startTime,
                    endTime
            );

            Booking savedBooking = bookingRepository.save(booking);

            reservation.setBookingId(savedBooking.getId());
            reservationRepository.save(reservation);

            return savedBooking;

        } catch (RuntimeException e) {

            reservationRepository.deleteById(reservationId);
            throw e;
        }
    }

    public List<Booking> getCustomerBookings(String email) {

        User customer = getUser(email);

        return bookingRepository
                .findByCustomerIdOrderByCreatedAtDesc(
                        customer.getId());
    }

    public List<Booking> getProviderBookings(String email) {

        User provider = getUser(email);

        if (!"PROVIDER".equals(provider.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only providers can view provider bookings");
        }

        return bookingRepository
                .findByProviderUserIdOrderByCreatedAtDesc(
                        provider.getId());
    }

    public Booking cancelBooking(
            String email,
            String bookingId) {

        User user = getUser(email);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"));

        boolean isCustomer =
                booking.getCustomerId().equals(user.getId());

        boolean isProvider =
                booking.getProviderUserId().equals(user.getId());

        if (!isCustomer && !isProvider) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to cancel this booking");
        }

        if ("CANCELLED".equals(booking.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Booking is already cancelled");
        }

        booking.setStatus("CANCELLED");

        Booking updatedBooking = bookingRepository.save(booking);

        String reservationId =
                booking.getProviderId() + "_" +
                booking.getBookingDate() + "_" +
                booking.getStartTime();

        reservationRepository.deleteById(reservationId);

        return updatedBooking;
    }
}
