package com.jacobo.cinekt.catalog.interfaces.rest.resources;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record ScreenLayoutResource(@NotEmpty List<@NotNull @Valid SeatPlacementResource> seats) {
}
