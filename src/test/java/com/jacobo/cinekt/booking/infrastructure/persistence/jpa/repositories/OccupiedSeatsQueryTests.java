package com.jacobo.cinekt.booking.infrastructure.persistence.jpa.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.jacobo.cinekt.booking.domain.model.aggregates.Booking;
import com.jacobo.cinekt.booking.domain.model.valueobjects.SeatHold;

@SpringBootTest
@Transactional
class OccupiedSeatsQueryTests {

    private static final Long SCREENING_ID = 990_000_001L;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private BookingSeatRepository bookingSeatRepository;

    @Test
    void confirmedSeatsAndLiveHoldsAreOccupiedButAnExpiredHoldIsNot() {
        // Arrange
        var now = Instant.now();
        var liveHold = new Booking(SCREENING_ID, 1L, List.of(seat(1L)), now.minus(Duration.ofMinutes(1)));
        var expiredHold = new Booking(SCREENING_ID, 2L, List.of(seat(2L)), now.minus(Duration.ofMinutes(10)));
        var confirmed = new Booking(SCREENING_ID, 3L, List.of(seat(3L)), now.minus(Duration.ofMinutes(2)));
        confirmed.confirm(now);
        bookingRepository.saveAllAndFlush(List.of(liveHold, expiredHold, confirmed));

        // Act
        var occupied = bookingSeatRepository.findOccupiedSeatIds(SCREENING_ID, now);

        // Assert
        assertThat(occupied).containsExactlyInAnyOrder(1L, 3L);
    }

    private static SeatHold seat(Long seatId) {
        return new SeatHold(seatId, new BigDecimal("18.00"));
    }
}
