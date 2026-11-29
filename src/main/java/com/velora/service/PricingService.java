package com.velora.service;

import com.velora.entity.Bike;
import com.velora.exception.InvalidBookingException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Server-side pricing. The client never supplies the amount charged.
 */
@Service
public class PricingService {

    private static final int MINUTES_PER_HOUR = 60;
    private static final int MINUTES_PER_DAY = 1_440;

    /**
     * Returns the cheaper of the hourly rate for the exact duration and the daily
     * rate for the number of started days.
     */
    public BigDecimal calculate(BigDecimal hourlyRate, BigDecimal dailyRate,
                                LocalDateTime start, LocalDateTime end) {
        if (hourlyRate == null || hourlyRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidBookingException("Bike hourly rate is invalid");
        }
        if (dailyRate == null || dailyRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidBookingException("Bike daily rate is invalid");
        }
        if (start == null || end == null || !end.isAfter(start)) {
            throw new InvalidBookingException("Rental period must end after it starts");
        }

        long durationMillis = Duration.between(start, end).toMillis();
        long minutes = Math.max(1L, Math.ceilDiv(durationMillis, 60_000L));
        BigDecimal hours = BigDecimal.valueOf(minutes)
                .divide(BigDecimal.valueOf(MINUTES_PER_HOUR), 4, RoundingMode.HALF_UP);
        long days = Math.ceilDiv(minutes, MINUTES_PER_DAY);

        BigDecimal hourlyCost = hourlyRate.multiply(hours).setScale(2, RoundingMode.HALF_UP);
        BigDecimal dailyCost = dailyRate.multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP);
        return hourlyCost.min(dailyCost);
    }

    public BigDecimal calculate(Bike bike, LocalDateTime start, LocalDateTime end) {
        return calculate(bike.getPricePerHour(), bike.getPricePerDay(), start, end);
    }
}
