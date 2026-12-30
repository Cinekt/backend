package com.jacobo.cinekt.catalog.domain.model.queries;

import java.time.LocalDate;

public record GetScreeningsByMovieAndDateQuery(Long movieId, LocalDate date) {
}
