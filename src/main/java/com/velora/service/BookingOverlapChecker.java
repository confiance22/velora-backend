package com.velora.service;

import com.velora.entity.Booking;
import com.velora.entity.BookingStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collection;

/**
 * Pure half-open interval logic used by booking creation and availability checks.
 */
@Component
public class BookingOverlapChecker {

    public boolean overlaps(LocalDateTime startA, LocalDateTime endA,
                            LocalDateTime startB, LocalDateTime endB) {
        return startA.isBefore(endB) && startB.isBefore(endA);
    }

    public boolean hasConflict(Collection<Booking> bookings,
                               LocalDateTime start, LocalDateTime end) {
        return bookings.stream()
                .filter(booking -> booking.getStatus() != BookingStatus.CANCELLED)
                .anyMatch(booking -> overlaps(
                        booking.getStartTime(), booking.getEndTime(), start, end));
    }
}
