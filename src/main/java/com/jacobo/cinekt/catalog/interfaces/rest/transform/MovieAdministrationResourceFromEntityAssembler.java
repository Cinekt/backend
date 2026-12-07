package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Movie;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.MovieAdministrationResource;

public class MovieAdministrationResourceFromEntityAssembler {
    public static MovieAdministrationResource toResourceFromEntity(Movie movie) {
        return new MovieAdministrationResource(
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
                movie.isFeatured(),
                movie.isUpcoming(),
                movie.isActive(),
                movie.getCreatedAt(),
                movie.getUpdatedAt());
    }
}
