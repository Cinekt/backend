package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.commands.CreateScreeningCommand;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.CreateScreeningResource;

public class CreateScreeningCommandFromResourceAssembler {

    public static CreateScreeningCommand toCommandFromResource(CreateScreeningResource resource) {
        return new CreateScreeningCommand(
                resource.movieId(),
                resource.screenId(),
                resource.startTime().toInstant(),
                resource.format());
    }
}
