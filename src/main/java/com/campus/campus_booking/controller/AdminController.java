package com.campus.campus_booking.controller;

import com.campus.campus_booking.model.*;
import com.campus.campus_booking.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService service;

    // ---------------------------
    // RESOURCE APIs
    // ---------------------------

    @PostMapping("/resource")
    public Resource addResource(@RequestBody Resource r) {
        return service.addResource(r);
    }

    @GetMapping("/resources")
    public List<Resource> getResources() {
        return service.getAllResources();
    }

    @DeleteMapping("/resource/{id}")
    public String deleteResource(@PathVariable Long id) {
        service.deleteResource(id);
        return "Resource Deleted";
    }

    // ---------------------------
    // BOOKING APIs
    // ---------------------------

    @GetMapping("/bookings")
    public List<Booking> getBookings() {
        return service.getAllBookings();
    }

    @PostMapping("/booking")
    public Booking createBooking(@RequestBody Booking b) {
        return service.createBooking(b);
    }
}