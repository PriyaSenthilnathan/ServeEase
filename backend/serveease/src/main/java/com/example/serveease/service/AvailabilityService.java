
package com.example.serveease.service;

import com.example.serveease.dto.AvailabilityRequest;
import com.example.serveease.dto.AvailableSlotsResponse;

import com.example.serveease.model.ProviderAvailability;
import com.example.serveease.model.ProviderProfile;
import com.example.serveease.model.User;

import com.example.serveease.repository.ProviderAvailabilityRepository;
import com.example.serveease.repository.ProviderProfileRepository;
import com.example.serveease.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class AvailabilityService {

    private final ProviderAvailabilityRepository availabilityRepository;
    private final ProviderProfileRepository providerRepository;
    private final UserRepository userRepository;

    public AvailabilityService(
            ProviderAvailabilityRepository availabilityRepository,
            ProviderProfileRepository providerRepository,
            UserRepository userRepository) {

        this.availabilityRepository = availabilityRepository;
        this.providerRepository = providerRepository;
        this.userRepository = userRepository;
    }

    private User getProviderUser(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        if (!"PROVIDER".equals(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only providers can manage availability");
        }

        return user;
    }

    private ProviderProfile getActiveProviderProfile(String userId) {

        ProviderProfile profile = providerRepository
                .findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Provider profile not found"));

        if (!profile.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Provider profile is inactive");
        }

        return profile;
    }

    private String validateDay(String day) {

        try {
            return DayOfWeek.valueOf(day.trim().toUpperCase()).name();
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid weekday. Use MONDAY to SUNDAY");
        }
    }

    private void validateSchedule(AvailabilityRequest request) {

        if (request.getStartTime() == null ||
                request.getEndTime() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start time and end time are required");
        }

        if (!request.getStartTime().isBefore(request.getEndTime())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End time must be later than start time");
        }

        if (request.getSlotDurationMinutes() < 15 ||
                request.getSlotDurationMinutes() > 240) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Slot duration must be between 15 and 240 minutes");
        }

        long availableMinutes = Duration.between(
                request.getStartTime(),
                request.getEndTime()
        ).toMinutes();

        if (availableMinutes < request.getSlotDurationMinutes()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Working hours must accommodate at least one full slot");
        }
    }

    public ProviderAvailability saveAvailability(
            String email,
            AvailabilityRequest request) {

        User user = getProviderUser(email);

        ProviderProfile profile =
                getActiveProviderProfile(user.getId());

        validateSchedule(request);

        String day = validateDay(request.getDayOfWeek());

        ProviderAvailability availability =
                availabilityRepository
                    .findByProviderIdAndDayOfWeek(
                            profile.getId(), day)
                    .orElseGet(() -> new ProviderAvailability(
                            profile.getId(),
                            user.getId(),
                            day,
                            request.getStartTime(),
                            request.getEndTime(),
                            request.getSlotDurationMinutes()
                    ));

        availability.setStartTime(request.getStartTime());
        availability.setEndTime(request.getEndTime());
        availability.setSlotDurationMinutes(
                request.getSlotDurationMinutes());
        availability.setActive(true);

        return availabilityRepository.save(availability);
    }

    public List<ProviderAvailability> getMyAvailability(String email) {

        User user = getProviderUser(email);

        getActiveProviderProfile(user.getId());

        List<ProviderAvailability> schedules =
                availabilityRepository.findByUserId(user.getId());

        schedules.sort(
                Comparator.comparing(
                        item -> DayOfWeek.valueOf(item.getDayOfWeek())
                )
        );

        return schedules;
    }

    public void disableAvailability(String email, String dayOfWeek) {

        User user = getProviderUser(email);

        ProviderProfile profile =
                getActiveProviderProfile(user.getId());

        String day = validateDay(dayOfWeek);

        ProviderAvailability availability =
                availabilityRepository
                    .findByProviderIdAndDayOfWeek(
                            profile.getId(), day)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Availability schedule not found"));

        availability.setActive(false);

        availabilityRepository.save(availability);
    }

    public AvailableSlotsResponse getAvailableSlots(
            String providerId,
            LocalDate date) {

        if (date == null || date.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please provide a valid current or future date");
        }

        ProviderProfile profile = providerRepository
                .findById(providerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Provider not found"));

        String day = date.getDayOfWeek().name();

        List<String> slots = new ArrayList<>();

        if (profile.isActive()) {

            ProviderAvailability availability =
                    availabilityRepository
                        .findByProviderIdAndDayOfWeek(
                                providerId, day)
                        .orElse(null);

            if (availability != null && availability.isActive()) {

                LocalTime slotStart = availability.getStartTime();
                LocalTime endTime = availability.getEndTime();

                int duration = availability.getSlotDurationMinutes();

                while (!slotStart.plusMinutes(duration)
                        .isAfter(endTime)) {

                    LocalTime slotEnd = slotStart.plusMinutes(duration);

                    slots.add(
                            slotStart + " - " + slotEnd
                    );

                    slotStart = slotEnd;
                }
            }
        }

        return new AvailableSlotsResponse(
                providerId,
                date,
                day,
                slots
        );
    }
}
