package com.jacobo.cinekt.catalog.domain.services;

import com.jacobo.cinekt.catalog.domain.model.aggregates.SeatTypeSurcharge;
import com.jacobo.cinekt.catalog.domain.model.commands.SetSeatTypeSurchargeCommand;

public interface SeatTypeSurchargeCommandService {

    SeatTypeSurcharge handle(SetSeatTypeSurchargeCommand command);
}
