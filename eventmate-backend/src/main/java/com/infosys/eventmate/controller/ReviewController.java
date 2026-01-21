package com.infosys.eventmate.controller;

import com.infosys.eventmate.dto.ReviewRequest;
import com.infosys.eventmate.entity.Review;
import com.infosys.eventmate.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "http://localhost:3000")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    // 1. USER: Submit Review
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/submit")
    public ResponseEntity<?> submitReview(@RequestBody ReviewRequest request, Authentication auth) {
        try {
            String msg = reviewService.submitReview(auth.getName(), request);
            return ResponseEntity.ok(Map.of("success", true, "message", msg));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 2. ADMIN: Get All Pending Reviews (UPDATED)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/pending")
    public ResponseEntity<List<Review>> getPendingReviews() {
        // This fixes the "Cannot resolve method" error once you update Service below
        return ResponseEntity.ok(reviewService.getAllPendingReviews());
    }

    // 3. ADMIN: Update Review Status (Approve OR Reject)
    // This replaces the old specific approve/delete endpoints to be more flexible
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{reviewId}/status")
    public ResponseEntity<?> updateReviewStatus(
            @PathVariable Long reviewId,
            @RequestParam String status) {
        Review updatedReview = reviewService.updateReviewStatus(reviewId, status);
        return ResponseEntity.ok(Map.of("success", true, "message", "Status updated to " + status));
    }

    // 4. PUBLIC: Get Reviews for an Event
    @GetMapping("/event/{eventId}")
    public List<Review> getEventReviews(@PathVariable Long eventId) {
        return reviewService.getEventReviews(eventId);
    }

    // 5. PUBLIC: Get Top Rated Events
    @GetMapping("/top-rated")
    public List<Map<String, Object>> getTopRatedEvents() {
        return reviewService.getTopRatedEvents();
    }

    // 6. USER: Get My Reviews
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/my-reviews")
    public List<Review> getMyReviews(Authentication auth) {
        return reviewService.getMyReviews(auth.getName());
    }

    // 7. ADMIN: Get ALL Reviews (Approved, Rejected, Pending)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<List<Review>> getAllReviews() {
        // Ensure your ReviewService has a getAllReviews() method that calls reviewRepository.findAll()
        return ResponseEntity.ok(reviewService.getAllReviews());
    }
}