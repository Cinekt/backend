package com.jacobo.cinekt.catalog.interfaces.rest.resources;

import java.time.Instant;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreeningFormat;

public record ScreeningResource(
        Long id,
        Long movieId,
        Long cinemaId,
        String cinemaName,
        Long screenId,
        String screenName,
        ScreeningFormat format,
        Instant startTime,
        Instant endTime) {
}
