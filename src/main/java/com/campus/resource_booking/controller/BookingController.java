package com.campus.resource_booking.controller;

import com.campus.resource_booking.model.Booking;
import com.campus.resource_booking.model.Resource;
import com.campus.resource_booking.model.User;
import com.campus.resource_booking.service.BookingService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequestMapping("/booking")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    // ── SEARCH — show all resources ───────────────────
    @GetMapping("/search")
    public String searchResources(Model model, HttpSession session) {
        if (session.getAttribute("loggedInUser") == null)
            return "redirect:/login";

        List<Resource> resources = bookingService.getAllResources();
        model.addAttribute("resources", resources);
        return "search";
    }

    // ── AVAILABILITY / CALENDAR VIEW ──────────────────
    @GetMapping("/availability")
    public String showAvailability(@RequestParam(required = false) Long resourceId,
                                    @RequestParam(required = false) String date,
                                    Model model, HttpSession session) {

        if (session.getAttribute("loggedInUser") == null)
            return "redirect:/login";

        List<Resource> resources = bookingService.getAllResources();
        model.addAttribute("resources", resources);

        if (resourceId != null && date != null) {
            Resource selected = resources.stream()
                    .filter(r -> r.getId().equals(resourceId))
                    .findFirst().orElse(null);

            if (selected != null) {
                LocalDate localDate = LocalDate.parse(date);
                List<Booking> bookings = bookingService
                        .getBookingsForResourceOnDate(selected, localDate);

                model.addAttribute("selectedResource", selected);
                model.addAttribute("selectedDate", date);
                model.addAttribute("bookings", bookings);
            }
        }

        return "calendar";
    }

    // ── BOOKING FORM FOR A SPECIFIC RESOURCE ──────────────────────────────────
    @GetMapping("/form")
    public String showBookingForm(@RequestParam(required = false) Long resourceId,
                                   Model model, HttpSession session) {
        if (session.getAttribute("loggedInUser") == null)
            return "redirect:/login";

        List<Resource> resources = bookingService.getAllResources();
        model.addAttribute("resources", resources);
        model.addAttribute("selectedResourceId", resourceId);
        return "booking-form";
    }

    // ── BOOKING SUBMISSION ────────────────────────────
    @PostMapping("/submit")
    public String submitBooking(@RequestParam Long resourceId,
                                 @RequestParam String date,
                                 @RequestParam String startTime,
                                 @RequestParam String endTime,
                                 @RequestParam(required = false) String purpose,
                                 HttpSession session,
                                 Model model) {

        if (session.getAttribute("loggedInUser") == null)
            return "redirect:/login";

        User loggedInUser = (User) session.getAttribute("loggedInUser");

        // Parse inputs
        LocalDate bookingDate   = LocalDate.parse(date);
        LocalTime start         = LocalTime.parse(startTime);
        LocalTime end           = LocalTime.parse(endTime);

        // Submit — returns null if success, conflicting booking if conflict
        Booking conflict = bookingService.submitBooking(
                resourceId, bookingDate, start, end, purpose, loggedInUser);

        if (conflict != null) {
            // Build new booking object just for display on conflict screen
            Booking newBooking = new Booking();
            newBooking.setUser(loggedInUser);
            newBooking.setDate(bookingDate);
            newBooking.setStartTime(start);
            newBooking.setEndTime(end);
            newBooking.setPurpose(purpose);

            // Attach resource to new booking for display
            Resource resource = bookingService.getAllResources()
                    .stream()
                    .filter(r -> r.getId().equals(resourceId))
                    .findFirst().orElse(null);
            newBooking.setResource(resource);

            // Store both in session for conflict screen
            session.setAttribute("conflictExisting", conflict);
            session.setAttribute("conflictNew", newBooking);

            return "redirect:/conflict";
        }

        // NO CONFLICT — build a display object to show on confirmation page
        Booking confirmedBooking = new Booking();
        confirmedBooking.setUser(loggedInUser);
        confirmedBooking.setDate(bookingDate);
        confirmedBooking.setStartTime(start);
        confirmedBooking.setEndTime(end);
        confirmedBooking.setPurpose(purpose);

        Resource bookedResource = bookingService.getAllResources()
                .stream()
                .filter(r -> r.getId().equals(resourceId))
                .findFirst().orElse(null);
        confirmedBooking.setResource(bookedResource);

        session.setAttribute("lastBooking", confirmedBooking);

        return "redirect:/booking/confirmation";
    }

    // ── CONFIRMATION PAGE ─────────────────────────────
    @GetMapping("/confirmation")
    public String showConfirmation(Model model, HttpSession session) {
        if (session.getAttribute("loggedInUser") == null)
            return "redirect:/login";

        User user = (User) session.getAttribute("loggedInUser");
        Booking lastBooking = (Booking) session.getAttribute("lastBooking");

        model.addAttribute("user", user);
        model.addAttribute("lastBooking", lastBooking);

        // Clear so refreshing the page doesn't re-show stale data
        session.removeAttribute("lastBooking");

        return "confirmation";
    }
}