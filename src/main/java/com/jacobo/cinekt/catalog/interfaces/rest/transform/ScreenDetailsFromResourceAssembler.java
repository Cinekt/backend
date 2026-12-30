package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreenDetails;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.ScreenDetailsResource;

public class ScreenDetailsFromResourceAssembler {

    public static ScreenDetails toDetailsFromResource(ScreenDetailsResource resource) {
        return new ScreenDetails(resource.name());
    }
}
