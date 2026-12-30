package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.aggregates.SeatTypeSurcharge;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.SeatTypeSurchargeResource;

public class SeatTypeSurchargeResourceFromEntityAssembler {

    public static SeatTypeSurchargeResource toResourceFromEntity(SeatTypeSurcharge surcharge) {
        return new SeatTypeSurchargeResource(surcharge.getId(), surcharge.getSeatType(), surcharge.getSurcharge());
    }
}
