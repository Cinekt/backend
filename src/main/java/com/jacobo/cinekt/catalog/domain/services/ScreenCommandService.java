package com.jacobo.cinekt.catalog.domain.services;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Screen;
import com.jacobo.cinekt.catalog.domain.model.commands.CreateScreenCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.DeactivateScreenCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.ReactivateScreenCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.ReplaceScreenLayoutCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.UpdateScreenCommand;

public interface ScreenCommandService {

    Screen handle(CreateScreenCommand command);

    Screen handle(UpdateScreenCommand command);

    void handle(DeactivateScreenCommand command);

    void handle(ReactivateScreenCommand command);

    Screen handle(ReplaceScreenLayoutCommand command);
}
