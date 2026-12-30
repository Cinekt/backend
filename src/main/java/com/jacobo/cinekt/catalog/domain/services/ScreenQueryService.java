package com.jacobo.cinekt.catalog.domain.services;

import java.util.List;
import java.util.Optional;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Screen;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllScreensByCinemaForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetScreenByIdForAdministrationQuery;

public interface ScreenQueryService {

    List<Screen> handle(GetAllScreensByCinemaForAdministrationQuery query);

    Optional<Screen> handle(GetScreenByIdForAdministrationQuery query);
}
