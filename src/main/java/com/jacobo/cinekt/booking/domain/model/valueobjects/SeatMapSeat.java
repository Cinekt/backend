package com.jacobo.cinekt.booking.domain.model.valueobjects;

import java.math.BigDecimal;

public record SeatMapSeat(Long seatId, int row, int column, String seatType, BigDecimal price,
        SeatAvailability status) {
}