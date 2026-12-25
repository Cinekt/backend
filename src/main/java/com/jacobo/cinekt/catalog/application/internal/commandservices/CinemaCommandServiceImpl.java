package com.jacobo.cinekt.catalog.application.internal.commandservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Cinema;
import com.jacobo.cinekt.catalog.domain.model.commands.CreateCinemaCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.DeactivateCinemaCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.ReactivateCinemaCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.UpdateCinemaCommand;
import com.jacobo.cinekt.catalog.domain.services.CinemaCommandService;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.CinemaRepository;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceConflictException;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceNotFoundException;

@Service
public class CinemaCommandServiceImpl implements CinemaCommandService {

    private final CinemaRepository cinemaRepository;

    public CinemaCommandServiceImpl(CinemaRepository cinemaRepository) {
        this.cinemaRepository = cinemaRepository;
    }

    @Override
    @Transactional
    public Cinema handle(CreateCinemaCommand command) {
        var name = command.details().name();
        if (cinemaRepository.existsByName(name)) {
            throw nameAlreadyInUse(name);
        }
        return cinemaRepository.save(new Cinema(command.details()));
    }

    @Override
    @Transactional
    public Cinema handle(UpdateCinemaCommand command) {
        var cinema = cinemaOrThrow(command.cinemaId());
        var name = command.details().name();
        if (cinemaRepository.existsByNameAndIdNot(name, command.cinemaId())) {
            throw nameAlreadyInUse(name);
        }
        cinema.updateDetails(command.details());
        return cinemaRepository.save(cinema);
    }

    @Override
    @Transactional
    public void handle(DeactivateCinemaCommand command) {
        var cinema = cinemaOrThrow(command.cinemaId());
        cinema.deactivate();
        cinemaRepository.save(cinema);
    }

    @Override
    @Transactional
    public void handle(ReactivateCinemaCommand command) {
        var cinema = cinemaOrThrow(command.cinemaId());
        cinema.reactivate();
        cinemaRepository.save(cinema);
    }

    private Cinema cinemaOrThrow(Long cinemaId) {
        return cinemaRepository.findById(cinemaId)
                .orElseThrow(() -> new ResourceNotFoundException("Cinema " + cinemaId + " was not found"));
    }

    private ResourceConflictException nameAlreadyInUse(String name) {
        return new ResourceConflictException("A cinema named " + name + " already exists");
    }
}
