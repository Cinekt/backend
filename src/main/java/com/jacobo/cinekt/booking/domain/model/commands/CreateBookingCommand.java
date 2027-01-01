package com.jacobo.cinekt.booking.domain.model.commands;

import java.util.List;

public record CreateBookingCommand(Long userId, Long screeningId, List<Long> seatIds) {
}