package com.campus.campus_booking.controller;

import com.campus.campus_booking.model.Booking;
import com.campus.campus_booking.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/conflict")
public class ConflictController {

    @Autowired
    private BookingRepository bookingRepo;

    // GET all pending conflicts
    @GetMapping("/pending")
    public List<Booking> getPendingBookings() {
        return bookingRepo.findAll()
                .stream()
                .filter(b -> b.getStatus().equals("PENDING"))
                .toList();
    }

    // RESOLVE CONFLICT
    @PostMapping("/resolve")
    public String resolveConflict(@RequestParam Long winnerId) {

        List<Booking> all = bookingRepo.findAll();

        Booking winner = bookingRepo.findById(winnerId).orElse(null);

        if (winner == null) return "Invalid ID";

        for (Booking b : all) {
            if (b.getResource().equals(winner.getResource()) &&
                b.getStartTime().equals(winner.getStartTime())) {

                if (b.getId().equals(winnerId)) {
                    b.setStatus("CONFIRMED");
                } else {
                    b.setStatus("REJECTED");
                }
                bookingRepo.save(b);
            }
        }

        return "Conflict Resolved";
    }
}