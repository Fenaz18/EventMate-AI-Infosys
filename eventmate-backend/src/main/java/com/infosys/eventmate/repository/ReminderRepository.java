package com.infosys.eventmate.repository;

import com.infosys.eventmate.entity.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    // Check if a reminder exists for this user and event
    boolean existsByUserIdAndEventIdAndNotificationType(Long userId, Long eventId, String notificationType);

    // Get all reminders sent to a specific user (Optional, for history view)
    List<Reminder> findByUserId(Long userId);
}