package com.jacobo.cinekt.booking.infrastructure.persistence.jpa.repositories;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jacobo.cinekt.booking.domain.model.aggregates.Booking;
import com.jacobo.cinekt.booking.domain.model.valueobjects.BookingStatus;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    boolean existsByUserIdAndScreeningIdAndStatusAndHoldExpiresAtAfter(Long userId, Long screeningId,
            BookingStatus status, Instant now);

    Optional<Booking> findByIdAndUserId(Long id, Long userId);

    List<Booking> findAllByStatusAndHoldExpiresAtLessThanEqual(BookingStatus status, Instant now);

    @EntityGraph(attributePaths = "seats")
    List<Booking> findAllByUserIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = "seats")
    @Query("""
            select b from Booking b
            where (:screeningId is null or b.screeningId = :screeningId)
              and (:status is null or b.status = :status)
            order by b.createdAt desc
            """)
    List<Booking> findAllForAdministration(@Param("screeningId") Long screeningId,
            @Param("status") BookingStatus status);
}
