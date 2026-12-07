package com.jacobo.cinekt.catalog.domain.services;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Movie;
import com.jacobo.cinekt.catalog.domain.model.commands.CreateMovieCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.DeactivateMovieCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.ReactivateMovieCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.UpdateMovieCommand;

public interface MovieCommandService {
    Movie handle(CreateMovieCommand command);

    Movie handle(UpdateMovieCommand command);

    void handle(DeactivateMovieCommand command);

    void handle(ReactivateMovieCommand command);
}
