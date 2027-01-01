package com.jacobo.cinekt.booking.interfaces.rest.resources;

import java.util.List;

import com.jacobo.cinekt.booking.domain.model.aggregates.Booking;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateBookingResource(
        @NotNull Long screeningId,
        @NotEmpty @Size(max = Booking.MAX_SEATS) List<@NotNull Long> seatIds) {
}