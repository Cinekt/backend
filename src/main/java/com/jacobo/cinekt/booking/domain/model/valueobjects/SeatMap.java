package com.jacobo.cinekt.booking.domain.model.valueobjects;

import java.util.List;

public record SeatMap(Long screeningId, int rows, int columns, List<SeatMapSeat> seats) {
}