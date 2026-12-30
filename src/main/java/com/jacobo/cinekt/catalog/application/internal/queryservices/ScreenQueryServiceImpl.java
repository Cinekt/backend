package com.jacobo.cinekt.catalog.application.internal.queryservices;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Screen;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllScreensByCinemaForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetScreenByIdForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.services.ScreenQueryService;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.ScreenRepository;

@Service
public class ScreenQueryServiceImpl implements ScreenQueryService {

    private final ScreenRepository screenRepository;

    public ScreenQueryServiceImpl(ScreenRepository screenRepository) {
        this.screenRepository = screenRepository;
    }

    @Override
    public List<Screen> handle(GetAllScreensByCinemaForAdministrationQuery query) {
        if (query.active() == null) {
            return screenRepository.findAllByCinemaIdOrderByNameAsc(query.cinemaId());
        }
        return screenRepository.findAllByCinemaIdAndActiveOrderByNameAsc(query.cinemaId(), query.active());
    }

    @Override
    public Optional<Screen> handle(GetScreenByIdForAdministrationQuery query) {
        return screenRepository.findWithSeatsById(query.screenId());
    }
}
