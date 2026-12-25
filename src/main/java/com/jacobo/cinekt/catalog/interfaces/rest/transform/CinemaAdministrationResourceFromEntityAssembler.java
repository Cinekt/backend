package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Cinema;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.CinemaAdministrationResource;

public class CinemaAdministrationResourceFromEntityAssembler {

    public static CinemaAdministrationResource toResourceFromEntity(Cinema cinema) {
        return new CinemaAdministrationResource(
                cinema.getId(),
                cinema.getName(),
                cinema.getAddress(),
                cinema.getImageKey(),
                cinema.isActive(),
                cinema.getCreatedAt(),
                cinema.getUpdatedAt());
    }
}
