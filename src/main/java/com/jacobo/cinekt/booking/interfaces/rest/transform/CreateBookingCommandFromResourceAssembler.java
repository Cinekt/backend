package com.jacobo.cinekt.booking.interfaces.rest.transform;

import com.jacobo.cinekt.booking.domain.model.commands.CreateBookingCommand;
import com.jacobo.cinekt.booking.interfaces.rest.resources.CreateBookingResource;

public class CreateBookingCommandFromResourceAssembler {

    public static CreateBookingCommand toCommandFromResource(Long userId, CreateBookingResource resource) {
        return new CreateBookingCommand(userId, resource.screeningId(), resource.seatIds());
    }
}