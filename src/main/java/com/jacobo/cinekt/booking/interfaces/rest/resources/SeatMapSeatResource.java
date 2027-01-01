package com.jacobo.cinekt.booking.interfaces.rest.resources;

import java.math.BigDecimal;

import com.jacobo.cinekt.booking.domain.model.valueobjects.SeatAvailability;

public record SeatMapSeatResource(Long seatId, int row, int column, String seatType, BigDecimal price,
        SeatAvailability status) {
}