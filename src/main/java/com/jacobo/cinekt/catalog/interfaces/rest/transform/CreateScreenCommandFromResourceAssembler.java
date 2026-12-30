package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.commands.CreateScreenCommand;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.ScreenDetailsResource;

public class CreateScreenCommandFromResourceAssembler {

    public static CreateScreenCommand toCommandFromResource(Long cinemaId, ScreenDetailsResource resource) {
        return new CreateScreenCommand(cinemaId, ScreenDetailsFromResourceAssembler.toDetailsFromResource(resource));
    }
}
