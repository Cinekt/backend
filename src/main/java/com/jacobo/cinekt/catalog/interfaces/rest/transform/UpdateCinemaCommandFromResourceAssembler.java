package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.commands.UpdateCinemaCommand;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.CinemaDetailsResource;

public class UpdateCinemaCommandFromResourceAssembler {

    public static UpdateCinemaCommand toCommandFromResource(Long cinemaId, CinemaDetailsResource resource) {
        return new UpdateCinemaCommand(cinemaId, CinemaDetailsFromResourceAssembler.toDetailsFromResource(resource));
    }
}
