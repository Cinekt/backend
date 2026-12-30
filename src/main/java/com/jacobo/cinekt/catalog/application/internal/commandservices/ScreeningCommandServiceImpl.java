package com.jacobo.cinekt.catalog.application.internal.commandservices;

import java.time.Clock;
import java.time.Instant;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Screening;
import com.jacobo.cinekt.catalog.domain.model.commands.CreateScreeningCommand;
import com.jacobo.cinekt.catalog.domain.services.ScreeningCommandService;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.FormatPriceRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.MovieRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.ScreenRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.ScreeningRepository;
import com.jacobo.cinekt.shared.domain.model.exceptions.InvalidRequestException;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceConflictException;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceNotFoundException;

@Service
public class ScreeningCommandServiceImpl implements ScreeningCommandService {

    private static final DateTimeFormatter LOCAL_DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ScreeningRepository screeningRepository;
    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;
    private final FormatPriceRepository formatPriceRepository;
    private final Clock clock;

    public ScreeningCommandServiceImpl(ScreeningRepository screeningRepository, MovieRepository movieRepository,
            ScreenRepository screenRepository, FormatPriceRepository formatPriceRepository, Clock clock) {
        this.screeningRepository = screeningRepository;
        this.movieRepository = movieRepository;
        this.screenRepository = screenRepository;
        this.formatPriceRepository = formatPriceRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public Screening handle(CreateScreeningCommand command) {
        var movie = movieRepository.findById(command.movieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie " + command.movieId() + " was not found"));
        var screen = screenRepository.findById(command.screenId())
                .orElseThrow(() -> new ResourceNotFoundException("Screen " + command.screenId() + " was not found"));
        if (!movie.isActive()) {
            throw new InvalidRequestException("Movie " + movie.getId() + " is deactivated and cannot be scheduled");
        }
        if (!screen.isActive() || !screen.getCinema().isActive()) {
            throw new InvalidRequestException("Screen " + screen.getId() + " or its cinema is deactivated");
        }
        if (!command.startTime().isAfter(clock.instant())) {
            throw new InvalidRequestException("A screening must start in the future");
        }
        var cinema = screen.getCinema();
        if (!formatPriceRepository.existsByCinemaIdAndFormat(cinema.getId(), command.format())) {
            throw new InvalidRequestException(
                    "Cinema " + cinema.getName() + " has no ticket price for format " + command.format());
        }

        var screening = new Screening(movie, screen, command.startTime(), command.format());
        var overlapping = screeningRepository.findOverlappingScreenings(
                command.screenId(), screening.getStartTime(), screening.getEndTime());
        if (!overlapping.isEmpty()) {
            var existing = overlapping.get(0);
            throw new ResourceConflictException("Screen " + command.screenId() + " already has a screening from "
                    + localTime(existing.getStartTime()) + " to " + localTime(existing.getEndTime()));
        }
        return screeningRepository.save(screening);
    }

    private String localTime(Instant instant) {
        return LOCAL_DATE_TIME.format(instant.atZone(clock.getZone()));
    }
}
