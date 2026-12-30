package com.jacobo.cinekt.catalog.interfaces.rest.resources;

import java.util.List;

public record ScreenWithLayoutResource(Long id, Long cinemaId, String name, boolean active, List<SeatResource> seats) {
}
