package com.jacobo.cinekt.booking.interfaces.rest.transform;

import com.jacobo.cinekt.booking.domain.model.aggregates.Booking;
import com.jacobo.cinekt.booking.interfaces.rest.resources.BookingResource;
import com.jacobo.cinekt.booking.interfaces.rest.resources.BookingSeatResource;

public class BookingResourceFromEntityAssembler {

    public static BookingResource toResourceFromEntity(Booking booking) {
        var seats = booking.getSeats().stream()
                .map(seat -> new BookingSeatResource(seat.getSeatId(), seat.getPrice()))
                .toList();
        return new BookingResource(booking.getId(), booking.getScreeningId(), booking.getUserId(),
                booking.getStatus(), booking.getHoldExpiresAt(), booking.getCreatedAt(), seats, booking.total());
    }
}