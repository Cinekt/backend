package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.commands.CreateCinemaCommand;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.CinemaDetailsResource;

public class CreateCinemaCommandFromResourceAssembler {

    public static CreateCinemaCommand toCommandFromResource(CinemaDetailsResource resource) {
        return new CreateCinemaCommand(CinemaDetailsFromResourceAssembler.toDetailsFromResource(resource));
    }
}
