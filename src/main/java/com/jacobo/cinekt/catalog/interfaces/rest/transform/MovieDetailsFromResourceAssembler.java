package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.MovieDetails;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.MovieDetailsResource;

public class MovieDetailsFromResourceAssembler {
    public static MovieDetails toDetailsFromResource(MovieDetailsResource resource) {
        return new MovieDetails(
                resource.title(),
                resource.synopsis(),
                resource.durationMinutes(),
                resource.rating(),
                resource.genre(),
                resource.posterKey(),
                resource.director(),
                resource.cast(),
                resource.releaseDate(),
                resource.featured(),
                resource.upcoming());
    }
}
