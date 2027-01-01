package com.jacobo.cinekt.booking.infrastructure.persistence.jpa.repositories;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jacobo.cinekt.booking.domain.model.entities.BookingSeat;

@Repository
public interface BookingSeatRepository extends JpaRepository<BookingSeat, Long> {

    @Query("""
            select bs.seatId from BookingSeat bs
            join bs.booking b
            where bs.screeningId = :screeningId
              and (b.status = com.jacobo.cinekt.booking.domain.model.valueobjects.BookingStatus.CONFIRMED
                   or (b.status = com.jacobo.cinekt.booking.domain.model.valueobjects.BookingStatus.HELD
                       and b.holdExpiresAt > :now))
            """)
    List<Long> findOccupiedSeatIds(@Param("screeningId") Long screeningId, @Param("now") Instant now);

    @EntityGraph(attributePaths = "booking")
    List<BookingSeat> findAllByScreeningIdAndSeatIdIn(Long screeningId, Collection<Long> seatIds);
}
