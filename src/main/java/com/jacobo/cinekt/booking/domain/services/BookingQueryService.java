package com.jacobo.cinekt.booking.domain.services;

import java.util.List;

import com.jacobo.cinekt.booking.domain.model.aggregates.Booking;
import com.jacobo.cinekt.booking.domain.model.queries.GetAllBookingsForAdministrationQuery;
import com.jacobo.cinekt.booking.domain.model.queries.GetBookingsOfUserQuery;
import com.jacobo.cinekt.booking.domain.model.queries.GetSeatMapQuery;
import com.jacobo.cinekt.booking.domain.model.valueobjects.SeatMap;

public interface BookingQueryService {

    SeatMap handle(GetSeatMapQuery query);

    List<Booking> handle(GetBookingsOfUserQuery query);

    List<Booking> handle(GetAllBookingsForAdministrationQuery query);
}