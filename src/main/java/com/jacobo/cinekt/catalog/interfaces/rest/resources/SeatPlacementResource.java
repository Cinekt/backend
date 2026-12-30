package com.jacobo.cinekt.catalog.interfaces.rest.resources;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatType;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SeatPlacementResource(
        @NotNull @Min(1) @Max(26) Integer rowNumber,
        @NotNull @Min(1) @Max(40) Integer columnNumber,
        @NotNull SeatType seatType) {
}
