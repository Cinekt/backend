package com.jacobo.cinekt.catalog.domain.model.commands;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.PriceAmount;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatType;

public record SetSeatTypeSurchargeCommand(SeatType seatType, PriceAmount surcharge) {
}
