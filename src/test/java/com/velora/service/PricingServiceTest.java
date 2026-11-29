package com.velora.service;

import com.velora.exception.InvalidBookingException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PricingServiceTest {

    private final PricingService pricingService = new PricingService();

    private static final LocalDateTime START = LocalDateTime.of(2026, 11, 30, 10, 0);

    @Test
    void usesHourlyRateForShortRentals() {
        BigDecimal price = pricingService.calculate(
                new BigDecimal("10.00"), new BigDecimal("100.00"),
                START, START.plusHours(3));

        assertEquals(new BigDecimal("30.00"), price);
    }

    @Test
    void usesDailyRateWhenRentalSpansMultipleStartedDays() {
        BigDecimal price = pricingService.calculate(
                new BigDecimal("10.00"), new BigDecimal("100.00"),
                START, START.plusHours(36));

        assertEquals(new BigDecimal("200.00"), price);
    }

    @Test
    void roundsPartialHoursAndStartedDays() {
        BigDecimal ninetyMinutes = pricingService.calculate(
                new BigDecimal("10.00"), new BigDecimal("100.00"),
                START, START.plusMinutes(90));
        assertEquals(new BigDecimal("15.00"), ninetyMinutes);

        BigDecimal justOverOneDay = pricingService.calculate(
                new BigDecimal("10.00"), new BigDecimal("100.00"),
                START, START.plusDays(1).plusMinutes(1));
        assertEquals(new BigDecimal("200.00"), justOverOneDay);
    }

    @Test
    void rejectsInvalidRatesAndPeriods() {
        assertThrows(InvalidBookingException.class, () -> pricingService.calculate(
                BigDecimal.ZERO, new BigDecimal("100.00"), START, START.plusHours(1)));
        assertThrows(InvalidBookingException.class, () -> pricingService.calculate(
                new BigDecimal("10.00"), new BigDecimal("100.00"), START, START));
    }
}
