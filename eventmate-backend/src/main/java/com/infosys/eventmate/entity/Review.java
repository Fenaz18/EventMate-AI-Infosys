package com.infosys.eventmate.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Rating: 1 to 5 stars
    private int rating;

    // Text feedback (Optional, can be null)
    @Column(columnDefinition = "TEXT")
    private String comment;

    // Status: "PENDING", "APPROVED", "REJECTED"
    // Default is PENDING so Admin has to approve it
    private String status = "PENDING";

    private LocalDateTime createdAt = LocalDateTime.now();

    // Which User wrote this?
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Which Event is this for?
    @ManyToOne
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    // --- GETTERS AND SETTERS ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Event getEvent() { return event; }
    public void setEvent(Event event) { this.event = event; }
}