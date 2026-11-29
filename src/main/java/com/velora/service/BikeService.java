package com.velora.service;

import com.velora.dto.AvailabilityResponse;
import com.velora.dto.BikeRequest;
import com.velora.dto.BikeResponse;
import com.velora.entity.Bike;
import com.velora.entity.BikeStatus;
import com.velora.entity.BikeType;
import com.velora.entity.Booking;
import com.velora.exception.BikeDeletionConflictException;
import com.velora.exception.InvalidBookingException;
import com.velora.exception.ResourceNotFoundException;
import com.velora.repository.BikeRepository;
import com.velora.repository.BookingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.JoinType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class BikeService {

    private final BikeRepository bikeRepository;
    private final BookingRepository bookingRepository;

    public BikeService(BikeRepository bikeRepository, BookingRepository bookingRepository) {
        this.bikeRepository = bikeRepository;
        this.bookingRepository = bookingRepository;
    }

    public Page<BikeResponse> list(BikeType type, BikeStatus status,
                                   BigDecimal minPrice, BigDecimal maxPrice,
                                   String color, Pageable pageable) {
        Specification<Bike> specification = (root, query, cb) -> cb.conjunction();

        if (type != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root.get("type"), type));
        }
        if (status != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (minPrice != null) {
            specification = specification.and((root, query, cb) ->
                    cb.ge(root.get("pricePerHour"), minPrice));
        }
        if (maxPrice != null) {
            specification = specification.and((root, query, cb) ->
                    cb.le(root.get("pricePerHour"), maxPrice));
        }
        if (color != null && !color.isBlank()) {
            specification = specification.and((root, query, cb) -> {
                query.distinct(true);
                return cb.equal(cb.lower(root.join("colorOptions", JoinType.INNER)),
                        color.trim().toLowerCase(Locale.ROOT));
            });
        }

        return bikeRepository.findAll(specification, pageable).map(BikeResponse::from);
    }

    public BikeResponse get(Long id) {
        return BikeResponse.from(requireBike(id));
    }

    public AvailabilityResponse availability(Long id, LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null || !to.isAfter(from)) {
            throw new InvalidBookingException("Availability window must end after it starts");
        }
        requireBike(id);
        List<Booking> conflicts = bookingRepository.findConflicts(
                id, from, to, com.velora.entity.BookingStatus.CANCELLED);
        List<AvailabilityResponse.BusyInterval> intervals = conflicts.stream()
                .map(booking -> new AvailabilityResponse.BusyInterval(
                        booking.getStartTime(), booking.getEndTime(), booking.getStatus()))
                .toList();

        return new AvailabilityResponse(id, from, to, intervals.isEmpty(), intervals);
    }

    @Transactional
    public Bike findByIdForUpdate(Long id) {
        return bikeRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bike", id));
    }

    @Transactional
    public BikeResponse create(BikeRequest request) {
        Bike bike = new Bike();
        applyRequest(request, bike);
        return BikeResponse.from(bikeRepository.save(bike));
    }

    @Transactional
    public BikeResponse update(Long id, BikeRequest request) {
        Bike bike = requireBike(id);
        applyRequest(request, bike);
        return BikeResponse.from(bikeRepository.save(bike));
    }

    @Transactional
    public void delete(Long id) {
        Bike bike = requireBike(id);
        if (bookingRepository.existsByBikeId(id)) {
            throw new BikeDeletionConflictException(id);
        }
        bikeRepository.delete(bike);
    }

    private Bike requireBike(Long id) {
        return bikeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bike", id));
    }

    private void applyRequest(BikeRequest request, Bike bike) {
        bike.setName(request.name().trim());
        bike.setType(request.type());
        bike.setDescription(request.description());
        bike.setPricePerHour(request.pricePerHour());
        bike.setPricePerDay(request.pricePerDay());
        bike.setColorOptions(new ArrayList<>(request.colorOptions()));
        bike.setModelUrl(request.modelUrl());
        bike.setImageUrl(request.imageUrl());
        bike.setStatus(request.status() == null ? BikeStatus.AVAILABLE : request.status());
        bike.setSpecs(new LinkedHashMap<>(request.specs()));
    }
}
