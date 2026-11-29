package com.velora.service;

import com.velora.dto.AdminStatsResponse;
import com.velora.entity.BookingStatus;
import com.velora.repository.BikeRepository;
import com.velora.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class AdminService {

    private final BikeRepository bikeRepository;
    private final BookingRepository bookingRepository;

    public AdminService(BikeRepository bikeRepository, BookingRepository bookingRepository) {
        this.bikeRepository = bikeRepository;
        this.bookingRepository = bookingRepository;
    }

    public AdminStatsResponse stats() {
        BigDecimal revenue = bookingRepository.sumRevenueExcluding(BookingStatus.CANCELLED);
        return new AdminStatsResponse(
                bikeRepository.count(),
                bookingRepository.countByStatus(BookingStatus.ACTIVE),
                bookingRepository.count(),
                revenue == null ? BigDecimal.ZERO.setScale(2) : revenue
        );
    }
}
