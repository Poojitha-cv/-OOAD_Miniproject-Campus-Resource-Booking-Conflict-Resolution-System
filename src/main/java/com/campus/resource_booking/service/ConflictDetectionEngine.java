package com.campus.resource_booking.service;

import com.campus.resource_booking.model.Booking;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConflictDetectionEngine {

    /**
     * MAJOR 2 — Conflict Detection Engine
     * Checks if newBooking overlaps with any existing booking.
     *
     * Overlap Rule:
     *   newStart < existingEnd  AND  newEnd > existingStart
     *
     * Returns the conflicting booking if found, else null.
     * Does NOT resolve — only detects.
     */
    public Booking detect(Booking newBooking, List<Booking> existingBookings) {

        for (Booking existing : existingBookings) {

            boolean overlaps =
                newBooking.getStartTime().isBefore(existing.getEndTime()) &&
                newBooking.getEndTime().isAfter(existing.getStartTime());

            if (overlaps) {
                return existing; // CONFLICT found — return the clashing booking
            }
        }

        return null; // No conflict
    }
}