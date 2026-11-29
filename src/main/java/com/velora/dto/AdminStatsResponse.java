package com.velora.dto;

import java.math.BigDecimal;

/**
 * Compact stats payload consumed by the admin dashboard.
 */
public record AdminStatsResponse(long totalBikes,
                                 long activeRentals,
                                 long totalBookings,
                                 BigDecimal revenue) {
}
