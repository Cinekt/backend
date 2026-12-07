package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.commands.CreateMovieCommand;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.MovieDetailsResource;

public class CreateMovieCommandFromResourceAssembler {
    public static CreateMovieCommand toCommandFromResource(MovieDetailsResource resource) {
        return new CreateMovieCommand(MovieDetailsFromResourceAssembler.toDetailsFromResource(resource));
    }
}
