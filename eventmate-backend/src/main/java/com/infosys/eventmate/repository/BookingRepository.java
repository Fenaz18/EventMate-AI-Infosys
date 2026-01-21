package com.infosys.eventmate.repository;

import com.infosys.eventmate.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Find all bookings by a specific user (For User Dashboard History)
    List<Booking> findByUserId(Long userId);

    // Find all bookings for a specific event (To check which seats are taken)
    List<Booking> findByEventId(Long eventId);
}