package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Cinema;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.CinemaResource;

public class CinemaResourceFromEntityAssembler {

    public static CinemaResource toResourceFromEntity(Cinema cinema) {
        return new CinemaResource(
                cinema.getId(),
                cinema.getName(),
                cinema.getAddress(),
                cinema.getImageKey());
    }
}
