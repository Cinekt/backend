package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.commands.UpdateScreenCommand;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.ScreenDetailsResource;

public class UpdateScreenCommandFromResourceAssembler {

    public static UpdateScreenCommand toCommandFromResource(Long screenId, ScreenDetailsResource resource) {
        return new UpdateScreenCommand(screenId, ScreenDetailsFromResourceAssembler.toDetailsFromResource(resource));
    }
}
