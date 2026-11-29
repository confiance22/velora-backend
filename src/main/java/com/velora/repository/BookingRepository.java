package com.velora.repository;

import com.velora.entity.Booking;
import com.velora.entity.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @EntityGraph(attributePaths = {"bike", "user"})
    List<Booking> findByUserIdOrderByStartTimeDesc(Long userId);

    @Override
    @EntityGraph(attributePaths = {"bike", "user"})
    Page<Booking> findAll(Pageable pageable);

    /**
     * Half-open overlap test: [start, end) vs. [existingStart, existingEnd).
     */
    @Query("""
            select b from Booking b
            where b.bike.id = :bikeId
              and b.status <> :excludedStatus
              and b.startTime < :endTime
              and b.endTime > :startTime
            order by b.startTime
            """)
    List<Booking> findConflicts(@Param("bikeId") Long bikeId,
                                @Param("startTime") LocalDateTime startTime,
                                @Param("endTime") LocalDateTime endTime,
                                @Param("excludedStatus") BookingStatus excludedStatus);

    boolean existsByBikeId(Long bikeId);

    long countByStatus(BookingStatus status);

    @Query("select coalesce(sum(b.totalPrice), 0) from Booking b where b.status <> :excludedStatus")
    BigDecimal sumRevenueExcluding(@Param("excludedStatus") BookingStatus excludedStatus);
}
