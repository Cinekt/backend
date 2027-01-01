package com.jacobo.cinekt.booking.domain.services;

import com.jacobo.cinekt.booking.domain.model.aggregates.Booking;
import com.jacobo.cinekt.booking.domain.model.commands.CreateBookingCommand;
import com.jacobo.cinekt.booking.domain.model.commands.ReleaseBookingCommand;
import com.jacobo.cinekt.booking.domain.model.commands.ReleaseExpiredBookingsCommand;

public interface BookingCommandService {

    Booking handle(CreateBookingCommand command);

    void handle(ReleaseBookingCommand command);

    int handle(ReleaseExpiredBookingsCommand command);
}