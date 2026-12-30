package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Screening;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.ScreeningResource;

public class ScreeningResourceFromEntityAssembler {

    public static ScreeningResource toResourceFromEntity(Screening screening) {
        var screen = screening.getScreen();
        var cinema = screen.getCinema();
        return new ScreeningResource(
                screening.getId(),
                screening.getMovie().getId(),
                cinema.getId(),
                cinema.getName(),
                screen.getId(),
                screen.getName(),
                screening.getFormat(),
                screening.getStartTime(),
                screening.getEndTime());
    }
}
