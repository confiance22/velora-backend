package com.velora.dto;

import com.velora.entity.BookingStatus;

import java.time.LocalDateTime;
import java.util.List;

public record AvailabilityResponse(Long bikeId,
                                   LocalDateTime from,
                                   LocalDateTime to,
                                   boolean available,
                                   List<BusyInterval> conflicts) {

    public record BusyInterval(LocalDateTime start, LocalDateTime end, BookingStatus status) {
    }
}
