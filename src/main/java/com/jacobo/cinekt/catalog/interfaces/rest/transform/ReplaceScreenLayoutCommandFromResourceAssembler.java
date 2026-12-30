package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.commands.ReplaceScreenLayoutCommand;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatLayout;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatPlacement;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.ScreenLayoutResource;

public class ReplaceScreenLayoutCommandFromResourceAssembler {

    public static ReplaceScreenLayoutCommand toCommandFromResource(Long screenId, ScreenLayoutResource resource) {
        var placements = resource.seats().stream()
                .map(seat -> new SeatPlacement(seat.rowNumber(), seat.columnNumber(), seat.seatType()))
                .toList();
        return new ReplaceScreenLayoutCommand(screenId, new SeatLayout(placements));
    }
}
