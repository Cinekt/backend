package com.jacobo.cinekt.catalog.domain.services;

import java.util.List;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Screening;
import com.jacobo.cinekt.catalog.domain.model.queries.GetScreeningsByMovieAndDateQuery;

public interface ScreeningQueryService {

    List<Screening> handle(GetScreeningsByMovieAndDateQuery query);
}
