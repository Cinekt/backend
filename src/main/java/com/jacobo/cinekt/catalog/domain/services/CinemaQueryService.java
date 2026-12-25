package com.jacobo.cinekt.catalog.domain.services;

import java.util.List;
import java.util.Optional;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Cinema;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllCinemasForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllCinemasQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetCinemaByIdForAdministrationQuery;

public interface CinemaQueryService {

    List<Cinema> handle(GetAllCinemasQuery query);

    List<Cinema> handle(GetAllCinemasForAdministrationQuery query);

    Optional<Cinema> handle(GetCinemaByIdForAdministrationQuery query);
}
