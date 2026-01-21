package com.infosys.eventmate.service;

import com.infosys.eventmate.dto.BookingRequest;
import com.infosys.eventmate.entity.Booking;
import com.infosys.eventmate.entity.Event;
import com.infosys.eventmate.entity.User;
import com.infosys.eventmate.repository.BookingRepository;
import com.infosys.eventmate.repository.EventRepository;
import com.infosys.eventmate.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

import java.util.ArrayList;
import java.util.List;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    // 1. Create a new booking
    @Transactional
    public Booking createBooking(BookingRequest request, String userEmail) {
        // A. Fetch User
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // B. Fetch Event
        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new RuntimeException("Event not found"));

        // C. Check if seats are already booked (Double Booking Prevention)
        List<String> alreadyBooked = getBookedSeatsByEventId(event.getId());

        for (String seat : request.getSeats()) {
            if (alreadyBooked.contains(seat)) {
                throw new RuntimeException("Seat " + seat + " is already booked! Please select another.");
            }
        }

        // D. Create Booking Entity
        Booking booking = new Booking(
                user,
                event,
                request.getSeats(),
                request.getTotalPrice(),
                request.getPaymentMethod()
        );

        //Generate Unique QR Code Data ---
                String uniqueQr = "BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        booking.setQrCode(uniqueQr);


        // E. Update Event's booked count
        event.setBookedSeats(event.getBookedSeats() + request.getSeats().size());
        eventRepository.save(event);

        // F. Save Booking
        return bookingRepository.save(booking);
    }

    // 2. Get list of all booked seats for an event (For the UI Grid)
    public List<String> getBookedSeatsByEventId(Long eventId) {
        List<Booking> bookings = bookingRepository.findByEventId(eventId);
        List<String> occupiedSeats = new ArrayList<>();

        for (Booking b : bookings) {
            occupiedSeats.addAll(b.getSelectedSeats());
        }
        return occupiedSeats;
    }

    // 3. Get User's History
    public List<Booking> getUserBookings(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return bookingRepository.findByUserId(user.getId());
    }

    //method to fetch all bookings
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }
}