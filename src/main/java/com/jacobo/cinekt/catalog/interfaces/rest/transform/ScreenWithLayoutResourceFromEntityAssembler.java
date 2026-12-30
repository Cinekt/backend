package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Screen;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.ScreenWithLayoutResource;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.SeatResource;

public class ScreenWithLayoutResourceFromEntityAssembler {

    public static ScreenWithLayoutResource toResourceFromEntity(Screen screen) {
        var seats = screen.getSeats().stream()
                .map(seat -> new SeatResource(seat.getId(), seat.getRowNumber(), seat.getColumnNumber(),
                        seat.getSeatType()))
                .toList();
        return new ScreenWithLayoutResource(
                screen.getId(),
                screen.getCinema().getId(),
                screen.getName(),
                screen.isActive(),
                seats);
    }
}
