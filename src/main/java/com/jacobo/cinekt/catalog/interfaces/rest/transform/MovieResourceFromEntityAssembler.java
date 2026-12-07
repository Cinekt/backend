package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Movie;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.MovieResource;

public class MovieResourceFromEntityAssembler {
    public static MovieResource toResourceFromEntity(Movie movie) {
        return new MovieResource(
                movie.getId(),
                movie.getSlug(),
                movie.getTitle(),
                movie.getSynopsis(),
                movie.getDurationMinutes(),
                movie.getRating(),
                movie.getGenre(),
                movie.getPosterKey(),
                movie.getDirector(),
                movie.getCastMembers(),
                movie.getReleaseDate(),
                movie.isFeatured());
    }
}
