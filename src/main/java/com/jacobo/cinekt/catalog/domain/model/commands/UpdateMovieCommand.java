package com.jacobo.cinekt.catalog.domain.model.commands;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.MovieDetails;

public record UpdateMovieCommand(Long movieId, MovieDetails details) {
}
