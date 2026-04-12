package com.campus.resource_booking.repository;

import com.campus.resource_booking.model.Booking;
import com.campus.resource_booking.model.Resource;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Fetch all bookings for a specific resource on a specific date
    List<Booking> findByResourceAndDate(Resource resource, LocalDate date);
}