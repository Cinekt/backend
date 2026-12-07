package com.jacobo.cinekt.catalog.domain.model.commands;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.MovieDetails;

public record CreateMovieCommand(MovieDetails details) {
}
