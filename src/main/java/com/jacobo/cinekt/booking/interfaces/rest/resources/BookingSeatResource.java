package com.jacobo.cinekt.booking.interfaces.rest.resources;

import java.math.BigDecimal;

public record BookingSeatResource(Long seatId, BigDecimal price) {
}