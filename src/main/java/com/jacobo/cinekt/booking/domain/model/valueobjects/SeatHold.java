package com.jacobo.cinekt.booking.domain.model.valueobjects;

import java.math.BigDecimal;

import com.jacobo.cinekt.shared.domain.model.exceptions.InvalidRequestException;

public record SeatHold(Long seatId, BigDecimal price) {

    public SeatHold {
        if (seatId == null) {
            throw new InvalidRequestException("A seat is required");
        }
        if (price == null || price.signum() < 0) {
            throw new InvalidRequestException("The price of seat " + seatId + " must be zero or more");
        }
        price = price.setScale(2);
    }
}
