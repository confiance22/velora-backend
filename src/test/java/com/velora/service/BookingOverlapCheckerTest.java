package com.velora.service;

import com.velora.entity.Booking;
import com.velora.entity.BookingStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingOverlapCheckerTest {

    private final BookingOverlapChecker checker = new BookingOverlapChecker();

    private static final LocalDateTime BASE = LocalDateTime.of(2026, 12, 1, 9, 0);

    @Test
    void detectsOverlappingIntervalsInEitherDirection() {
        assertTrue(checker.overlaps(BASE, BASE.plusHours(2),
                BASE.plusHours(1), BASE.plusHours(3)));
        assertTrue(checker.overlaps(BASE.plusHours(1), BASE.plusHours(3),
                BASE, BASE.plusHours(2)));
        assertTrue(checker.hasConflict(
                List.of(booking(BASE, BASE.plusHours(2), BookingStatus.CONFIRMED)),
                BASE.plusMinutes(30), BASE.plusHours(1)));
    }

    @Test
    void treatsAdjacentIntervalsAsNonOverlapping() {
        assertFalse(checker.overlaps(BASE, BASE.plusHours(2),
                BASE.plusHours(2), BASE.plusHours(4)));
        assertFalse(checker.hasConflict(
                List.of(booking(BASE, BASE.plusHours(2), BookingStatus.ACTIVE)),
                BASE.plusHours(2), BASE.plusHours(4)));
    }

    @Test
    void ignoresCancelledBookings() {
        assertFalse(checker.hasConflict(
                List.of(booking(BASE, BASE.plusHours(4), BookingStatus.CANCELLED)),
                BASE.plusHours(1), BASE.plusHours(2)));
    }

    private Booking booking(LocalDateTime start, LocalDateTime end, BookingStatus status) {
        Booking booking = new Booking();
        booking.setStartTime(start);
        booking.setEndTime(end);
        booking.setStatus(status);
        return booking;
    }
}
