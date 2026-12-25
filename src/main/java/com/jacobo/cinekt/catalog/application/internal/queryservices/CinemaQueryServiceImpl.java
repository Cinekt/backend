package com.jacobo.cinekt.catalog.application.internal.queryservices;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Cinema;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllCinemasForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllCinemasQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetCinemaByIdForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.services.CinemaQueryService;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.CinemaRepository;

@Service
public class CinemaQueryServiceImpl implements CinemaQueryService {

    private final CinemaRepository cinemaRepository;

    public CinemaQueryServiceImpl(CinemaRepository cinemaRepository) {
        this.cinemaRepository = cinemaRepository;
    }

    @Override
    public List<Cinema> handle(GetAllCinemasQuery query) {
        return cinemaRepository.findAllByActiveTrueOrderByNameAsc();
    }

    @Override
    public List<Cinema> handle(GetAllCinemasForAdministrationQuery query) {
        if (query.active() == null) {
            return cinemaRepository.findAllByOrderByNameAsc();
        }
        return cinemaRepository.findAllByActiveOrderByNameAsc(query.active());
    }

    @Override
    public Optional<Cinema> handle(GetCinemaByIdForAdministrationQuery query) {
        return cinemaRepository.findById(query.cinemaId());
    }
}
