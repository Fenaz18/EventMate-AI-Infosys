package com.infosys.eventmate.service;

import com.infosys.eventmate.dto.ReviewRequest;
import com.infosys.eventmate.entity.Event;
import com.infosys.eventmate.entity.Review;
import com.infosys.eventmate.entity.User;
import com.infosys.eventmate.repository.EventRepository;
import com.infosys.eventmate.repository.ReviewRepository;
import com.infosys.eventmate.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private UserRepository userRepository;

    //  USER: Submit a Review
    public String submitReview(String userEmail, ReviewRequest request) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new RuntimeException("User not found"));
        Event event = eventRepository.findById(request.getEventId()).orElseThrow(() -> new RuntimeException("Event not found"));

        // Check duplicate
        if (reviewRepository.existsByUserIdAndEventId(user.getId(), event.getId())) {
            throw new RuntimeException("You have already reviewed this event.");
        }

        Review review = new Review();
        review.setUser(user);
        review.setEvent(event);
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setStatus("PENDING"); // Default status

        reviewRepository.save(review);
        return "Review submitted successfully! Waiting for approval.";
    }

    // 1. ADMIN: Get All Pending Reviews
    public List<Review> getAllPendingReviews() {
        return reviewRepository.findByStatus("PENDING");
    }

    // 2. Update status (Approve or Reject)
    public Review updateReviewStatus(Long reviewId, String newStatus) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        review.setStatus(newStatus); // "APPROVED" or "REJECTED"
        return reviewRepository.save(review);
    }

    // 3. ADMIN: Approve Review
    public void approveReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId).orElseThrow();
        review.setStatus("APPROVED");
        reviewRepository.save(review);
    }

    // 4. ADMIN: Delete/Reject Review
    public void deleteReview(Long reviewId) {
        reviewRepository.deleteById(reviewId);
    }

    // 5. PUBLIC: Get Approved Reviews for an Event
    public List<Review> getEventReviews(Long eventId) {
        return reviewRepository.findByEventIdAndStatus(eventId, "APPROVED");
    }

    public List<Review> getMyReviews(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
        return reviewRepository.findByUserId(user.getId());
    }

    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }



    // 6. HOME: Hybrid Card with Slider Logic
    public List<Map<String, Object>> getTopRatedEvents() {
        // 1. Fetch ALL approved reviews
        List<Review> approvedReviews = reviewRepository.findByStatus("APPROVED");

        // 2. Group by Event
        Map<Long, List<Review>> reviewsByEvent = approvedReviews.stream()
                .collect(Collectors.groupingBy(r -> r.getEvent().getId()));

        List<Map<String, Object>> result = new ArrayList<>();

        for (List<Review> eventReviews : reviewsByEvent.values()) {
            if (eventReviews.isEmpty()) continue;

            Event event = eventReviews.get(0).getEvent();

            // A. Calculate Global Average (For the Badge)
            double avgRating = eventReviews.stream()
                    .mapToInt(Review::getRating)
                    .average()
                    .orElse(0.0);

            // B. Collect ALL reviews for this event into a list (For the Slider)
            List<Map<String, Object>> reviewList = eventReviews.stream()
                    .sorted((r1, r2) -> Integer.compare(r2.getRating(), r1.getRating())) // High to Low
                    .map(r -> {
                        Map<String, Object> rMap = new HashMap<>();
                        rMap.put("userName", r.getUser().getName());
                        rMap.put("userComment", r.getComment());
                        rMap.put("userRating", r.getRating());
                        return rMap;
                    })
                    .collect(Collectors.toList());

            // C. Build the Response Map
            Map<String, Object> map = new HashMap<>();
            map.put("event", event);
            map.put("averageRating", avgRating);
            map.put("reviews", reviewList); // Sending the LIST now!

            result.add(map);
        }

        // Sort events by highest average
        result.sort((m1, m2) -> Double.compare(
                (Double) m2.get("averageRating"),
                (Double) m1.get("averageRating")
        ));

        return result;
    }
}