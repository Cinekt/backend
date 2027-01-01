package com.jacobo.cinekt.booking.domain.model.commands;

public record ReleaseBookingCommand(Long userId, Long bookingId) {
}