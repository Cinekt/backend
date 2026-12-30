package com.jacobo.cinekt.catalog.domain.services;

import java.util.List;

import com.jacobo.cinekt.catalog.domain.model.aggregates.FormatPrice;
import com.jacobo.cinekt.catalog.domain.model.queries.GetFormatPricesByCinemaQuery;

public interface FormatPriceQueryService {

    List<FormatPrice> handle(GetFormatPricesByCinemaQuery query);
}
