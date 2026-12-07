package com.jacobo.cinekt.catalog.domain.services;

import java.util.List;
import java.util.Optional;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Movie;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllMoviesForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllMoviesQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetMovieByIdForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetMovieBySlugQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetUpcomingMoviesQuery;

public interface MovieQueryService {
    List<Movie> handle(GetAllMoviesQuery query);

    List<Movie> handle(GetUpcomingMoviesQuery query);

    Optional<Movie> handle(GetMovieBySlugQuery query);

    List<Movie> handle(GetAllMoviesForAdministrationQuery query);

    Optional<Movie> handle(GetMovieByIdForAdministrationQuery query);
}
