package com.jacobo.cinekt.catalog.application.internal.commandservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Screen;
import com.jacobo.cinekt.catalog.domain.model.commands.CreateScreenCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.DeactivateScreenCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.ReactivateScreenCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.ReplaceScreenLayoutCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.UpdateScreenCommand;
import com.jacobo.cinekt.catalog.domain.services.ScreenCommandService;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.CinemaRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.ScreenRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.ScreeningRepository;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceConflictException;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceNotFoundException;

@Service
public class ScreenCommandServiceImpl implements ScreenCommandService {

    private final ScreenRepository screenRepository;
    private final CinemaRepository cinemaRepository;
    private final ScreeningRepository screeningRepository;

    public ScreenCommandServiceImpl(ScreenRepository screenRepository, CinemaRepository cinemaRepository,
            ScreeningRepository screeningRepository) {
        this.screenRepository = screenRepository;
        this.cinemaRepository = cinemaRepository;
        this.screeningRepository = screeningRepository;
    }

    @Override
    @Transactional
    public Screen handle(CreateScreenCommand command) {
        var cinema = cinemaRepository.findById(command.cinemaId())
                .orElseThrow(() -> new ResourceNotFoundException("Cinema " + command.cinemaId() + " was not found"));
        var name = command.details().name();
        if (screenRepository.existsByCinemaIdAndName(command.cinemaId(), name)) {
            throw nameAlreadyInUse(name);
        }
        return screenRepository.save(new Screen(cinema, command.details()));
    }

    @Override
    @Transactional
    public Screen handle(UpdateScreenCommand command) {
        var screen = screenOrThrow(command.screenId());
        var name = command.details().name();
        if (screenRepository.existsByCinemaIdAndNameAndIdNot(screen.getCinema().getId(), name, command.screenId())) {
            throw nameAlreadyInUse(name);
        }
        screen.updateDetails(command.details());
        return screenRepository.save(screen);
    }

    @Override
    @Transactional
    public void handle(DeactivateScreenCommand command) {
        var screen = screenOrThrow(command.screenId());
        screen.deactivate();
        screenRepository.save(screen);
    }

    @Override
    @Transactional
    public void handle(ReactivateScreenCommand command) {
        var screen = screenOrThrow(command.screenId());
        screen.reactivate();
        screenRepository.save(screen);
    }

    @Override
    @Transactional
    public Screen handle(ReplaceScreenLayoutCommand command) {
        var screen = screenOrThrow(command.screenId());
        if (screeningRepository.existsByScreenId(command.screenId())) {
            throw new ResourceConflictException("Screen " + command.screenId()
                    + " already has screenings, so its seat layout can no longer be replaced");
        }
        screen.clearLayout();
        screenRepository.flush();
        screen.applyLayout(command.layout());
        screenRepository.flush();
        return screen;
    }

    private Screen screenOrThrow(Long screenId) {
        return screenRepository.findById(screenId)
                .orElseThrow(() -> new ResourceNotFoundException("Screen " + screenId + " was not found"));
    }

    private ResourceConflictException nameAlreadyInUse(String name) {
        return new ResourceConflictException("This cinema already has a screen named " + name);
    }
}
