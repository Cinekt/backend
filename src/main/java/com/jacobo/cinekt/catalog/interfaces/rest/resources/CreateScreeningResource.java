package com.jacobo.cinekt.catalog.interfaces.rest.resources;

import java.time.OffsetDateTime;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreeningFormat;

import jakarta.validation.constraints.NotNull;

public record CreateScreeningResource(
        @NotNull Long movieId,
        @NotNull Long screenId,
        @NotNull OffsetDateTime startTime,
        @NotNull ScreeningFormat format) {
}
