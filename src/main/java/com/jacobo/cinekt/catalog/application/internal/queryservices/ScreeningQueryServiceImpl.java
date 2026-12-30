package com.jacobo.cinekt.catalog.application.internal.queryservices;

import java.time.Clock;
import java.util.List;

import org.springframework.stereotype.Service;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Screening;
import com.jacobo.cinekt.catalog.domain.model.queries.GetScreeningsByMovieAndDateQuery;
import com.jacobo.cinekt.catalog.domain.services.ScreeningQueryService;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.ScreeningRepository;

@Service
public class ScreeningQueryServiceImpl implements ScreeningQueryService {

    private final ScreeningRepository screeningRepository;
    private final Clock clock;

    public ScreeningQueryServiceImpl(ScreeningRepository screeningRepository, Clock clock) {
        this.screeningRepository = screeningRepository;
        this.clock = clock;
    }

    @Override
    public List<Screening> handle(GetScreeningsByMovieAndDateQuery query) {
        var startOfDay = query.date().atStartOfDay(clock.getZone()).toInstant();
        var startOfNextDay = query.date().plusDays(1).atStartOfDay(clock.getZone()).toInstant();
        var now = clock.instant();
        var from = now.isAfter(startOfDay) ? now : startOfDay;
        if (!from.isBefore(startOfNextDay)) {
            return List.of();
        }
        return screeningRepository.findPublicScreeningsOfMovieBetween(query.movieId(), from, startOfNextDay);
    }
}
