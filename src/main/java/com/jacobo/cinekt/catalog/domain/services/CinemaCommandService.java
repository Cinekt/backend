package com.jacobo.cinekt.catalog.domain.services;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Cinema;
import com.jacobo.cinekt.catalog.domain.model.commands.CreateCinemaCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.DeactivateCinemaCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.ReactivateCinemaCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.UpdateCinemaCommand;

public interface CinemaCommandService {

    Cinema handle(CreateCinemaCommand command);

    Cinema handle(UpdateCinemaCommand command);

    void handle(DeactivateCinemaCommand command);

    void handle(ReactivateCinemaCommand command);
}
