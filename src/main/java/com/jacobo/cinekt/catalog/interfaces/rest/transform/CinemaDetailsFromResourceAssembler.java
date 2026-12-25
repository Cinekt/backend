package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.CinemaDetails;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.CinemaDetailsResource;

public class CinemaDetailsFromResourceAssembler {

    public static CinemaDetails toDetailsFromResource(CinemaDetailsResource resource) {
        return new CinemaDetails(
                resource.name(),
                resource.address(),
                resource.imageKey());
    }
}
