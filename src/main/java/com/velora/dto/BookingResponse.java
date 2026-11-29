package com.velora.dto;

import com.velora.entity.Booking;
import com.velora.entity.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookingResponse(Long id,
                              Long bikeId,
                              BikeResponse bike,
                              UserResponse user,
                              LocalDateTime startTime,
                              LocalDateTime endTime,
                              BigDecimal totalPrice,
                              BookingStatus status,
                              LocalDateTime createdAt) {

    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getBike().getId(),
                BikeResponse.from(booking.getBike()),
                UserResponse.from(booking.getUser()),
                booking.getStartTime(),
                booking.getEndTime(),
                booking.getTotalPrice(),
                booking.getStatus(),
                booking.getCreatedAt()
        );
    }
}
