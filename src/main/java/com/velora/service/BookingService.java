package com.velora.service;

import com.velora.dto.BookingRequest;
import com.velora.dto.BookingResponse;
import com.velora.dto.BookingStatusRequest;
import com.velora.entity.Bike;
import com.velora.entity.BikeStatus;
import com.velora.entity.Booking;
import com.velora.entity.BookingStatus;
import com.velora.entity.User;
import com.velora.exception.BikeUnavailableException;
import com.velora.exception.BookingConflictException;
import com.velora.exception.ForbiddenActionException;
import com.velora.exception.InvalidBookingException;
import com.velora.exception.ResourceNotFoundException;
import com.velora.repository.BookingRepository;
import com.velora.security.CurrentUserProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class BookingService {

    private static final Set<BookingStatus> CANCELLABLE_STATUSES =
            Set.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    private final BookingRepository bookingRepository;
    private final BikeService bikeService;
    private final PricingService pricingService;
    private final BookingOverlapChecker overlapChecker;
    private final CurrentUserProvider currentUserProvider;

    public BookingService(BookingRepository bookingRepository,
                          BikeService bikeService,
                          PricingService pricingService,
                          BookingOverlapChecker overlapChecker,
                          CurrentUserProvider currentUserProvider) {
        this.bookingRepository = bookingRepository;
        this.bikeService = bikeService;
        this.pricingService = pricingService;
        this.overlapChecker = overlapChecker;
        this.currentUserProvider = currentUserProvider;
    }

    public BookingResponse create(BookingRequest request) {
        User user = currentUserProvider.requireUser();
        LocalDateTime start = request.startTime();
        LocalDateTime end = request.endTime();
        validatePeriod(start, end);

        Bike bike = bikeService.findByIdForUpdate(request.bikeId());
        if (bike.getStatus() != BikeStatus.AVAILABLE) {
            throw new BikeUnavailableException(bike.getId());
        }

        List<Booking> existing = bookingRepository.findConflicts(
                bike.getId(), start, end, BookingStatus.CANCELLED);
        if (overlapChecker.hasConflict(existing, start, end)) {
            throw new BookingConflictException(
                    "This bike is already booked for part of the requested period");
        }

        BigDecimal totalPrice = pricingService.calculate(bike, start, end);
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setBike(bike);
        booking.setStartTime(start);
        booking.setEndTime(end);
        booking.setTotalPrice(totalPrice);
        booking.setStatus(BookingStatus.PENDING);
        return BookingResponse.from(bookingRepository.saveAndFlush(booking));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> myBookings() {
        User user = currentUserProvider.requireUser();
        return bookingRepository.findByUserIdOrderByStartTimeDesc(user.getId())
                .stream()
                .map(BookingResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> allBookings(Pageable pageable) {
        currentUserProvider.requireAdmin();
        return bookingRepository.findAll(pageable).map(BookingResponse::from);
    }

    public BookingResponse cancel(Long bookingId) {
        User user = currentUserProvider.requireUser();
        Booking booking = requireBooking(bookingId);

        boolean admin = currentUserProvider.isAdmin();
        if (!admin && !booking.getUser().getId().equals(user.getId())) {
            throw new ForbiddenActionException("You can only cancel your own bookings");
        }
        if (!LocalDateTime.now().isBefore(booking.getStartTime())) {
            throw new InvalidBookingException("A booking can only be cancelled before its start time");
        }
        if (!CANCELLABLE_STATUSES.contains(booking.getStatus())) {
            throw new InvalidBookingException("Only pending or confirmed bookings can be cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        return BookingResponse.from(bookingRepository.save(booking));
    }

    public BookingResponse updateStatus(Long bookingId, BookingStatusRequest request) {
        currentUserProvider.requireAdmin();
        Booking booking = requireBooking(bookingId);
        booking.setStatus(request.status());
        return BookingResponse.from(bookingRepository.save(booking));
    }

    private void validatePeriod(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new InvalidBookingException("Rental period must end after it starts");
        }
        if (!start.isAfter(LocalDateTime.now())) {
            throw new InvalidBookingException("Rental start time must be in the future");
        }
    }

    private Booking requireBooking(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id));
    }
}
