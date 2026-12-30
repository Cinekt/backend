package com.jacobo.cinekt.catalog.domain.model.commands;

import java.time.Instant;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreeningFormat;

public record CreateScreeningCommand(Long movieId, Long screenId, Instant startTime, ScreeningFormat format) {
}
