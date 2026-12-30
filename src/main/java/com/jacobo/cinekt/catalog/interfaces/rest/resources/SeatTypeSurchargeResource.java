package com.jacobo.cinekt.catalog.interfaces.rest.resources;

import java.math.BigDecimal;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatType;

public record SeatTypeSurchargeResource(Long id, SeatType seatType, BigDecimal surcharge) {
}
