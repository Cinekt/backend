package com.jacobo.cinekt.booking.interfaces.rest.transform;

import com.jacobo.cinekt.booking.domain.model.valueobjects.SeatMap;
import com.jacobo.cinekt.booking.interfaces.rest.resources.SeatMapResource;
import com.jacobo.cinekt.booking.interfaces.rest.resources.SeatMapSeatResource;

public class SeatMapResourceFromValueObjectAssembler {

    public static SeatMapResource toResourceFromValueObject(SeatMap seatMap) {
        var seats = seatMap.seats().stream()
                .map(seat -> new SeatMapSeatResource(seat.seatId(), seat.row(), seat.column(), seat.seatType(),
                        seat.price(), seat.status()))
                .toList();
        return new SeatMapResource(seatMap.screeningId(), seatMap.rows(), seatMap.columns(), seats);
    }
}