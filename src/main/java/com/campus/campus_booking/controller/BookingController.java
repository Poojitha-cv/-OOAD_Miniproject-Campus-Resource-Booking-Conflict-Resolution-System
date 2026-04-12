package com.campus.campus_booking.controller;

import com.campus.campus_booking.model.Booking;
import com.campus.campus_booking.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/booking")
public class BookingController {

    @Autowired
    private AdminService service;

    @PostMapping("/recurring")
    public String recurring(@RequestBody Booking booking,
                            @RequestParam int count) {

        for (int i = 0; i < count; i++) {
            service.createBooking(booking);
        }

        return "Recurring Created";
    }
}