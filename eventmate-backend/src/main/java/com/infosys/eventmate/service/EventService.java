package com.infosys.eventmate.service;

import com.infosys.eventmate.dto.CreateEventRequest;
import com.infosys.eventmate.entity.Event;
import com.infosys.eventmate.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    @Autowired
    private EventRepository eventRepository;

    public Event createEvent(CreateEventRequest request, String createdBy) {
        // Validate dates
        if (request.getEndDateTime().isBefore(request.getStartDateTime())) {
            throw new RuntimeException("End date/time must be after start date/time");
        }

        Event event = new Event();
        event.setTitle(request.getTitle());
        event.setStartDateTime(request.getStartDateTime());
        event.setEndDateTime(request.getEndDateTime());
        event.setVenue(request.getVenue());
        event.setCategory(request.getCategory());
        event.setDescription(request.getDescription());
        event.setImagePath(request.getImagePath());
        event.setAvailableSeats(request.getAvailableSeats());
        event.setPrice(request.getPrice());
        event.setSeatingType(request.getSeatingType() != null ? request.getSeatingType() : "General");
        event.setStatus(request.getStatus());
        event.setTags(request.getTags());
        event.setOrganizerDetails(request.getOrganizerDetails());
        event.setCreatedBy(createdBy);

        return eventRepository.save(event);
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public List<Event> getPublishedEvents() {
        return eventRepository.findByStatus("PUBLISHED");
    }

    public Event getEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));
    }

    public void deleteEvent(Long id) {
        eventRepository.deleteById(id);
    }

    // NEW METHOD: Get total event count
    public long getTotalEventCount() {
        return eventRepository.count();
    }
}