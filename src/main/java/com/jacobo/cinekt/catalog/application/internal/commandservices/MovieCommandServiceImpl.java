package com.jacobo.cinekt.catalog.application.internal.commandservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Movie;
import com.jacobo.cinekt.catalog.domain.model.commands.CreateMovieCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.DeactivateMovieCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.ReactivateMovieCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.UpdateMovieCommand;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.MovieDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.Slug;
import com.jacobo.cinekt.catalog.domain.services.MovieCommandService;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.MovieRepository;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceConflictException;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceNotFoundException;

@Service
public class MovieCommandServiceImpl implements MovieCommandService {

    private static final int MAX_SLUG_CANDIDATES = 50;

    private final MovieRepository movieRepository;

    public MovieCommandServiceImpl(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Override
    @Transactional
    public Movie handle(CreateMovieCommand command) {
        var movie = new Movie(command.details(), availableSlugFor(command.details()));
        return movieRepository.save(movie);
    }

    @Override
    @Transactional
    public Movie handle(UpdateMovieCommand command) {
        var movie = movieOrThrow(command.movieId());
        movie.updateDetails(command.details());
        return movieRepository.save(movie);
    }

    @Override
    @Transactional
    public void handle(DeactivateMovieCommand command) {
        var movie = movieOrThrow(command.movieId());
        movie.deactivate();
        movieRepository.save(movie);
    }

    @Override
    @Transactional
    public void handle(ReactivateMovieCommand command) {
        var movie = movieOrThrow(command.movieId());
        movie.reactivate();
        movieRepository.save(movie);
    }

    private Slug availableSlugFor(MovieDetails details) {
        var fromTitle = Slug.from(details.title());
        if (isAvailable(fromTitle)) {
            return fromTitle;
        }
        var withReleaseYear = fromTitle.withSuffix(String.valueOf(details.releaseDate().getYear()));
        if (isAvailable(withReleaseYear)) {
            return withReleaseYear;
        }
        for (var candidateNumber = 2; candidateNumber <= MAX_SLUG_CANDIDATES; candidateNumber++) {
            var candidate = withReleaseYear.withSuffix(String.valueOf(candidateNumber));
            if (isAvailable(candidate)) {
                return candidate;
            }
        }
        throw new ResourceConflictException(
                "Too many movies share the title " + details.title() + " to derive a unique public URL");
    }

    private boolean isAvailable(Slug slug) {
        return !slug.isReserved() && !movieRepository.existsBySlug(slug.value());
    }

    private Movie movieOrThrow(Long movieId) {
        return movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie " + movieId + " was not found"));
    }
}
