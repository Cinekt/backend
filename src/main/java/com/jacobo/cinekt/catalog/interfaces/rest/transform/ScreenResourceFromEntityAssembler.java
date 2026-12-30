package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Screen;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.ScreenResource;

public class ScreenResourceFromEntityAssembler {

    public static ScreenResource toResourceFromEntity(Screen screen) {
        return new ScreenResource(
                screen.getId(),
                screen.getCinema().getId(),
                screen.getName(),
                screen.isActive(),
                screen.getCreatedAt(),
                screen.getUpdatedAt());
    }
}
