package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.commands.UpdateMovieCommand;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.MovieDetailsResource;

public class UpdateMovieCommandFromResourceAssembler {
    public static UpdateMovieCommand toCommandFromResource(Long movieId, MovieDetailsResource resource) {
        return new UpdateMovieCommand(movieId, MovieDetailsFromResourceAssembler.toDetailsFromResource(resource));
    }
}
