package com.campus.campus_booking.service;

import com.campus.campus_booking.model.*;
import com.campus.campus_booking.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    @Autowired
    private ResourceRepository resourceRepo;

    @Autowired
    private BookingRepository bookingRepo;

    // RESOURCE
    public Resource addResource(Resource r) {
        return resourceRepo.save(r);
    }

    public List<Resource> getAllResources() {
        return resourceRepo.findAll();
    }

    public void deleteResource(Long id) {
        resourceRepo.deleteById(id);
    }

    public List<Booking> getAllBookings() {
        return bookingRepo.findAll();
    }

    // BOOKING WITH CONFLICT → PENDING
    public Booking createBooking(Booking newBooking) {

        List<Booking> existing = bookingRepo.findByResource(newBooking.getResource());

        for (Booking b : existing) {
            if (b.getStartTime().equals(newBooking.getStartTime())) {

                newBooking.setStatus("PENDING");
                b.setStatus("PENDING");
                bookingRepo.save(b);

                return bookingRepo.save(newBooking);
            }
        }

        newBooking.setStatus("CONFIRMED");
        return bookingRepo.save(newBooking);
    }
}