package com.infosys.eventmate.service;

import com.infosys.eventmate.entity.Booking;
import com.infosys.eventmate.entity.Reminder;
import com.infosys.eventmate.entity.User;
import com.infosys.eventmate.repository.BookingRepository;
import com.infosys.eventmate.repository.ReminderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReminderService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ReminderRepository reminderRepository;

    // Logic: Check all bookings and send reminders if due
    public String sendUpcomingReminders() {
        List<Booking> allBookings = bookingRepository.findAll();
        int sentCount = 0;

        for (Booking booking : allBookings) {
            User user = booking.getUser();
            LocalDateTime eventDate = booking.getEvent().getStartDateTime();
            LocalDateTime now = LocalDateTime.now();

            // Calculate "Days Left"
            long daysLeft = ChronoUnit.DAYS.between(now, eventDate);

            // LOGIC: Only remind if 0 (Today) or 1 (Tomorrow) days left
            // You can change this to <= 2 if you want 2 days before
            if (daysLeft >= 0 && daysLeft <= 1) {

                // 1. Check EMAIL Preference
                if (user.isEmailNotifications()) {
                    boolean alreadySent = reminderRepository.existsByUserIdAndEventIdAndNotificationType(
                            user.getId(), booking.getEvent().getId(), "EMAIL");

                    if (!alreadySent) {
                        sendFakeEmail(user, booking.getEvent().getTitle(), daysLeft);
                        saveReminder(user, booking, "EMAIL");
                        sentCount++;
                    }
                }

                // 2. Check PUSH Preference
                if (user.isPushNotifications()) {
                    boolean alreadySent = reminderRepository.existsByUserIdAndEventIdAndNotificationType(
                            user.getId(), booking.getEvent().getId(), "PUSH");

                    if (!alreadySent) {
                        sendFakePush(user, booking.getEvent().getTitle(), daysLeft);
                        saveReminder(user, booking, "PUSH");
                        sentCount++;
                    }
                }
            }
        }
        return "Check Complete. Sent " + sentCount + " new reminders.";
    }

    // Save history to database so we don't send duplicates
    private void saveReminder(User user, Booking booking, String type) {
        Reminder reminder = new Reminder();
        reminder.setUser(user);
        reminder.setEvent(booking.getEvent());
        reminder.setNotificationType(type);
        reminder.setSentAt(LocalDateTime.now());
        reminder.setStatus("SENT");
        reminderRepository.save(reminder);
    }

    // --- MOCK SENDERS (Prints to Console) ---
    private void sendFakeEmail(User user, String eventName, long days) {
        String timeText = (days == 0) ? "TODAY!" : "Tomorrow!";
        System.out.println("\n------------------------------------------------");
        System.out.println(">>> [EMAIL SENT] To: " + user.getEmail());
        System.out.println(">>> Subject: Upcoming Event Reminder");
        System.out.println(">>> Body: Hello " + user.getName() + ", your event '" + eventName + "' is happening " + timeText);
        System.out.println("------------------------------------------------\n");
    }

    private void sendFakePush(User user, String eventName, long days) {
        System.out.println(">>> [PUSH NOTIFICATION] Ping! " + eventName + " is coming up.");
    }
}