package com.jacobo.cinekt.catalog.domain.model.commands;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreenDetails;

public record CreateScreenCommand(Long cinemaId, ScreenDetails details) {
}
