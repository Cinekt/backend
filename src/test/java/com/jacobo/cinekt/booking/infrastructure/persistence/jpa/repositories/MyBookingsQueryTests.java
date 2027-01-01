package com.jacobo.cinekt.booking.infrastructure.persistence.jpa.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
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
class MyBookingsQueryTests {

    private static final Long SCREENING_ID = 990_000_002L;
    private static final Long ANA = 990_000_101L;
    private static final Long BRUNO = 990_000_102L;

    @Autowired
    private BookingRepository bookingRepository;

    @Test
    void aUserOnlySeesTheirOwnBookings() {
        // Arrange
        var now = Instant.now();
        var anas = new Booking(SCREENING_ID, ANA, List.of(new SeatHold(1L, new BigDecimal("18.00"))), now);
        var brunos = new Booking(SCREENING_ID, BRUNO, List.of(new SeatHold(2L, new BigDecimal("18.00"))), now);
        bookingRepository.saveAllAndFlush(List.of(anas, brunos));

        // Act
        var anasBookings = bookingRepository.findAllByUserIdOrderByCreatedAtDesc(ANA);

        // Assert
        assertThat(anasBookings).extracting(Booking::getUserId).containsOnly(ANA);
        assertThat(anasBookings).hasSize(1);
    }
}
