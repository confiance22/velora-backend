package com.velora.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record BookingRequest(
        @NotNull @Positive Long bikeId,

        @NotNull @Future LocalDateTime startTime,

        @NotNull LocalDateTime endTime
) {
    @JsonIgnore
    @AssertTrue(message = "endTime must be after startTime")
    public boolean isValidPeriod() {
        return startTime != null && endTime != null && endTime.isAfter(startTime);
    }
}
