//package com.infosys.eventmate.controller;
//
//import com.infosys.eventmate.entity.User;
//import com.infosys.eventmate.repository.UserRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.security.core.Authentication;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@RestController
//@RequestMapping("/api/admin")
//@CrossOrigin(origins = "http://localhost:3000")
//public class AdminController {
//
//    @Autowired
//    private UserRepository userRepository;
//
//    // Only ADMIN role can access
//    @PreAuthorize("hasRole('ADMIN')")
//    @GetMapping("/dashboard")
//    public ResponseEntity<Map<String, Object>> getAdminDashboard(Authentication authentication) {
//        Map<String, Object> response = new HashMap<>();
//
//        // Get user by email
//        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
//
//        response.put("message", "Welcome to Admin Dashboard");
//        response.put("name", user != null ? user.getName() : "Admin");
//        response.put("email", authentication.getName());
//        response.put("role", "ADMIN");
//
//        // Get real statistics
//        long totalUsers = userRepository.count();
//        response.put("totalUsers", totalUsers);
//        response.put("totalEvents", 10);
//        response.put("totalBookings", 25);
//
//        return ResponseEntity.ok(response);
//    }
//
//    @PreAuthorize("hasRole('ADMIN')")
//    @GetMapping("/users")
//    public ResponseEntity<Map<String, Object>> getAllUsers(Authentication authentication) {
//        Map<String, Object> response = new HashMap<>();
//
//        // Get all users (excluding password for security)
//        List<User> users = userRepository.findAll();
//
//        response.put("message", "All registered users");
//        response.put("totalUsers", users.size());
//        response.put("users", users);
//
//        return ResponseEntity.ok(response);
//    }
//
//    @PreAuthorize("hasRole('ADMIN')")
//    @GetMapping("/users/{id}")
//    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
//        Map<String, Object> response = new HashMap<>();
//
//        User user = userRepository.findById(id).orElse(null);
//
//        if (user != null) {
//            response.put("message", "User found");
//            response.put("user", user);
//            return ResponseEntity.ok(response);
//        } else {
//            response.put("message", "User not found");
//            return ResponseEntity.status(404).body(response);
//        }
//    }
//
//    @PreAuthorize("hasRole('ADMIN')")
//    @DeleteMapping("/users/{id}")
//    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long id) {
//        Map<String, Object> response = new HashMap<>();
//
//        if (userRepository.existsById(id)) {
//            userRepository.deleteById(id);
//            response.put("message", "User deleted successfully");
//            return ResponseEntity.ok(response);
//        } else {
//            response.put("message", "User not found");
//            return ResponseEntity.status(404).body(response);
//        }
//    }
//}

package com.infosys.eventmate.controller;

import com.infosys.eventmate.entity.User;
import com.infosys.eventmate.entity.Booking;
import com.infosys.eventmate.repository.UserRepository;
import com.infosys.eventmate.service.BookingService;
import com.infosys.eventmate.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.infosys.eventmate.repository.BookingRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:3000")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private EventService eventService;

    @Autowired
    private BookingRepository bookingRepository;

    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getAdminDashboard(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();

        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        response.put("message", "Welcome to Admin Dashboard");
        response.put("name", user != null ? user.getName() : "Admin");
        response.put("email", authentication.getName());
        response.put("role", "ADMIN");

        response.put("totalUsers", userRepository.count());
        response.put("totalEvents", eventService.getTotalEventCount()); // ✅ FIXED: Now uses real count
        response.put("totalBookings", bookingRepository.count());

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getAllUsers(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        List<User> users = userRepository.findAll();
        response.put("message", "All registered users");
        response.put("users", users);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @GetMapping("/bookings")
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

    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @GetMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        User user = userRepository.findById(id).orElse(null);
        if (user != null) {
            response.put("message", "User found");
            response.put("user", user);
            return ResponseEntity.ok(response);
        } else {
            response.put("message", "User not found");
            return ResponseEntity.status(404).body(response);
        }
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            response.put("message", "User deleted successfully");
            return ResponseEntity.ok(response);
        } else {
            response.put("message", "User not found");
            return ResponseEntity.status(404).body(response);
        }
    }
}