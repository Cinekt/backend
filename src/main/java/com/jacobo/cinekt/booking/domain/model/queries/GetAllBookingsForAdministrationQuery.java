package com.jacobo.cinekt.booking.domain.model.queries;

import com.jacobo.cinekt.booking.domain.model.valueobjects.BookingStatus;

public record GetAllBookingsForAdministrationQuery(Long screeningId, BookingStatus status) {
}