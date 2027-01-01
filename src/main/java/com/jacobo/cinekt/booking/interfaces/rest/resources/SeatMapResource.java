package com.jacobo.cinekt.booking.interfaces.rest.resources;

import java.util.List;

public record SeatMapResource(Long screeningId, int rows, int columns, List<SeatMapSeatResource> seats) {
}