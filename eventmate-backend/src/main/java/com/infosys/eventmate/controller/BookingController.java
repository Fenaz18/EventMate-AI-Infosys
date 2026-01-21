package com.infosys.eventmate.controller;

import com.infosys.eventmate.dto.BookingRequest;
import com.infosys.eventmate.entity.Booking;
import com.infosys.eventmate.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

        import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "http://localhost:3000")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    // 1. Create Booking
    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createBooking(
            @RequestBody BookingRequest request,
            Authentication authentication) {
        // ... (Keep existing code) ...
        Map<String, Object> response = new HashMap<>();
        try {
            Booking booking = bookingService.createBooking(request, authentication.getName());
            response.put("success", true);
            response.put("message", "Booking confirmed successfully!");
            response.put("bookingId", booking.getId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 2. Get Booked Seats
    @GetMapping("/booked-seats/{eventId}")
    public ResponseEntity<Map<String, Object>> getBookedSeats(@PathVariable Long eventId) {
        // ... (Keep existing code) ...
        Map<String, Object> response = new HashMap<>();
        List<String> seats = bookingService.getBookedSeatsByEventId(eventId);
        response.put("success", true);
        response.put("seats", seats);
        return ResponseEntity.ok(response);
    }

    // 3. Get My Bookings
    @GetMapping("/my-bookings")
    public ResponseEntity<Map<String, Object>> getMyBookings(Authentication authentication) {
        // ... (Keep existing code) ...
        Map<String, Object> response = new HashMap<>();
        try {
            List<Booking> bookings = bookingService.getUserBookings(authentication.getName());
            response.put("success", true);
            response.put("bookings", bookings);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to fetch bookings");
            return ResponseEntity.badRequest().body(response);
        }
    }

    // --- RESTORED ENDPOINT ---
    // 4. ADMIN: Get ALL Bookings (Moved back here)
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllBookings() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Booking> bookings = bookingService.getAllBookings();
            response.put("success", true);
            response.put("bookings", bookings);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to fetch bookings");
            return ResponseEntity.badRequest().body(response);
        }
    }
}