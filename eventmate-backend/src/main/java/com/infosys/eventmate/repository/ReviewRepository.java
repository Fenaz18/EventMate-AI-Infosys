package com.infosys.eventmate.repository;

import com.infosys.eventmate.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByUserId(Long userId);

    // 1. For Public/User View: Only show APPROVED reviews for an event
    List<Review> findByEventIdAndStatus(Long eventId, String status);

    // 2. For Admin View: See reviews by status (e.g., "PENDING")
    List<Review> findByStatus(String status);

    // 3. For Duplicate Check: Has this user already reviewed this event?
    boolean existsByUserIdAndEventId(Long userId, Long eventId);

    // 4. To calculate Top Rated Events: Get all approved reviews
    List<Review> findByStatusAndRatingGreaterThanEqual(String status, int rating);

}