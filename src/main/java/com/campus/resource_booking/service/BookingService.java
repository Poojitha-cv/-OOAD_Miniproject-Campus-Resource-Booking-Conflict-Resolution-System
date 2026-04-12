package com.campus.resource_booking.service;

import com.campus.resource_booking.model.Booking;
import com.campus.resource_booking.model.Resource;
import com.campus.resource_booking.model.User;
import com.campus.resource_booking.repository.BookingRepository;
import com.campus.resource_booking.repository.ResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private ConflictDetectionEngine conflictDetectionEngine;

    // MAJOR 1 — Get all resources for dropdown
    public List<Resource> getAllResources() {
        return resourceRepository.findAll();
    }

    // MAJOR 1 — Get bookings for a resource on a date (calendar view)
    public List<Booking> getBookingsForResourceOnDate(Resource resource, LocalDate date) {
        return bookingRepository.findByResourceAndDate(resource, date);
    }

    /**
     * MAJOR 1 — Submit a booking
     * Internally calls ConflictDetectionEngine (Major 2)
     *
     * Returns: null if saved successfully
     *          conflicting Booking object if conflict found
     */
    public Booking submitBooking(Long resourceId, LocalDate date,
                                  LocalTime startTime, LocalTime endTime,
                                  String purpose, User loggedInUser) {

        // Build the new booking object
        Resource resource = resourceRepository.findById(resourceId).orElseThrow();

        Booking newBooking = new Booking();
        newBooking.setUser(loggedInUser);
        newBooking.setResource(resource);
        newBooking.setDate(date);
        newBooking.setStartTime(startTime);
        newBooking.setEndTime(endTime);
        newBooking.setPurpose(purpose);

        // Fetch existing bookings for same resource + date
        List<Booking> existing = bookingRepository.findByResourceAndDate(resource, date);

        // Run Conflict Detection Engine
        Booking conflict = conflictDetectionEngine.detect(newBooking, existing);

        if (conflict != null) {
            // CONFLICT — do NOT save, return conflicting booking
            // Store new booking temporarily in session (handled in controller)
            return conflict;
        }

        // NO CONFLICT — save and confirm
        newBooking.setStatus(Booking.BookingStatus.CONFIRMED);
        bookingRepository.save(newBooking);
        return null; // null = success
    }

    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id).orElse(null);
    }

    public void saveBooking(Booking booking) {
        bookingRepository.save(booking);
    }
}