package com.jacobo.cinekt.booking.interfaces.rest.resources;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import com.jacobo.cinekt.booking.domain.model.valueobjects.BookingStatus;

public record BookingResource(Long id, Long screeningId, Long userId, BookingStatus status, Instant holdExpiresAt,
        Date createdAt, List<BookingSeatResource> seats, BigDecimal total) {
}