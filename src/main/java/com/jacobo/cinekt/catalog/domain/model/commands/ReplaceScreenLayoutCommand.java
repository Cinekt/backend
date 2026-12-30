package com.jacobo.cinekt.catalog.domain.model.commands;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatLayout;

public record ReplaceScreenLayoutCommand(Long screenId, SeatLayout layout) {
}
