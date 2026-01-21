package com.infosys.eventmate.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reminders")
public class Reminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Which user got the reminder?
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Which event was it for?
    @ManyToOne
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    // When was it sent?
    private LocalDateTime sentAt;

    // Type: "EMAIL" or "PUSH"
    private String notificationType;

    // Status: "SENT", "FAILED"
    private String status;

    // --- GETTERS AND SETTERS ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Event getEvent() { return event; }
    public void setEvent(Event event) { this.event = event; }

    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }

    public String getNotificationType() { return notificationType; }
    public void setNotificationType(String notificationType) { this.notificationType = notificationType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}