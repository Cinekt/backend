package com.jacobo.cinekt.catalog.interfaces.rest.resources;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatType;

public record SeatResource(Long id, int rowNumber, int columnNumber, SeatType seatType) {
}
