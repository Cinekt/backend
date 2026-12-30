package com.jacobo.cinekt.catalog.domain.services;

import java.util.List;

import com.jacobo.cinekt.catalog.domain.model.aggregates.SeatTypeSurcharge;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllSeatTypeSurchargesQuery;

public interface SeatTypeSurchargeQueryService {

    List<SeatTypeSurcharge> handle(GetAllSeatTypeSurchargesQuery query);
}
