package com.jacobo.cinekt.catalog.domain.model.commands;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.CinemaDetails;

public record UpdateCinemaCommand(Long cinemaId, CinemaDetails details) {
}
