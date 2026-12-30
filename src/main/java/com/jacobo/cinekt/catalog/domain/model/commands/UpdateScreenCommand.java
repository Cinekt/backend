package com.jacobo.cinekt.catalog.domain.model.commands;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreenDetails;

public record UpdateScreenCommand(Long screenId, ScreenDetails details) {
}
