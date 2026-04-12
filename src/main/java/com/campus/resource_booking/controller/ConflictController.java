package com.campus.resource_booking.controller;

import com.campus.resource_booking.model.Booking;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ConflictController {

    /**
     * MINOR 2 — Conflict UI Screen
     * Shows both bookings side by side.
     * Does NOT resolve — just displays the conflict.
     */
    @GetMapping("/conflict")
    public String showConflict(HttpSession session, Model model) {

        Booking existing = (Booking) session.getAttribute("conflictExisting");
        Booking newBooking = (Booking) session.getAttribute("conflictNew");

        if (existing == null || newBooking == null)
            return "redirect:/booking/search";

        model.addAttribute("existingBooking", existing);
        model.addAttribute("newBooking", newBooking);

        return "conflict";
    }
}