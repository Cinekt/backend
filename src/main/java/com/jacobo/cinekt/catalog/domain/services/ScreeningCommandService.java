package com.jacobo.cinekt.catalog.domain.services;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Screening;
import com.jacobo.cinekt.catalog.domain.model.commands.CreateScreeningCommand;

public interface ScreeningCommandService {

    Screening handle(CreateScreeningCommand command);
}
