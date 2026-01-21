package com.infosys.eventmate.controller;

import com.infosys.eventmate.dto.UpdateProfileRequest;
import com.infosys.eventmate.entity.Booking; // Added Import
import com.infosys.eventmate.entity.User;
import com.infosys.eventmate.repository.BookingRepository;
import com.infosys.eventmate.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime; // Added Import
import java.util.HashMap;
import java.util.List; // Added Import
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getUserDashboard(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();

        // Get user by email
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);

        if (user == null) {
            response.put("message", "User not found");
            return ResponseEntity.badRequest().body(response);
        }

        // --- UPDATED LOGIC: Calculate counts dynamically ---

        // 1. Get ALL bookings for this user
        List<Booking> userBookings = bookingRepository.findByUserId(user.getId());

        // 2. Calculate "Booking History" (Total bookings made)
        int realBookingCount = userBookings.size();

        // 3. Calculate "Upcoming Events" (Only future events)
        long upcomingCount = userBookings.stream()
                .filter(b -> b.getEvent().getStartDateTime().isAfter(LocalDateTime.now()))
                .count();

        response.put("message", "Welcome to User Dashboard");
        response.put("name", user.getName());
        response.put("email", user.getEmail());
        response.put("role", "USER");

        // 4. Send the REAL counts
        response.put("upcomingEvents", upcomingCount); // <--- Updated to use real count
        response.put("availableEvents", 8); // Kept as mock per your request
        response.put("bookingHistory", realBookingCount);

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getUserProfile(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);

        if (user != null) {
            response.put("success", true);
            response.put("name", user.getName());
            response.put("email", user.getEmail());
            response.put("phone", user.getPhone());
            response.put("role", user.getRole());
            response.put("createdAt", user.getCreatedAt());
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "User not found");
            return ResponseEntity.status(404).body(response);
        }
    }

    @PreAuthorize("hasRole('USER')")
    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateUserProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Authentication authentication) {

        Map<String, Object> response = new HashMap<>();
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);

        if (user != null) {
            user.setName(request.getName());
            user.setPhone(request.getPhone());
            userRepository.save(user);

            response.put("success", true);
            response.put("message", "Profile updated successfully");
            response.put("name", user.getName());
            response.put("email", user.getEmail());
            response.put("phone", user.getPhone());
            response.put("role", user.getRole());

            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "User not found");
            return ResponseEntity.status(404).body(response);
        }
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/events")
    public ResponseEntity<Map<String, Object>> getMyEvents(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Your events");
        response.put("email", authentication.getName());
        response.put("events", "List of user's events will appear here");

        return ResponseEntity.ok(response);
    }

    // 1. GET PREFERENCES
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/preferences")
    public ResponseEntity<Map<String, Boolean>> getPreferences(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        Map<String, Boolean> response = new HashMap<>();

        if (user != null) {
            response.put("email", user.isEmailNotifications());
            response.put("push", user.isPushNotifications());
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.badRequest().build();
    }

    // 2. UPDATE PREFERENCES
    @PreAuthorize("hasRole('USER')")
    @PutMapping("/preferences")
    public ResponseEntity<Map<String, Object>> updatePreferences(
            @RequestBody Map<String, Boolean> preferences,
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        Map<String, Object> response = new HashMap<>();

        if (user != null) {
            if (preferences.containsKey("email")) {
                user.setEmailNotifications(preferences.get("email"));
            }
            if (preferences.containsKey("push")) {
                user.setPushNotifications(preferences.get("push"));
            }
            userRepository.save(user);

            response.put("success", true);
            response.put("message", "Preferences updated successfully");
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.badRequest().body(Map.of("success", false));
    }
}