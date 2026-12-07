package com.jacobo.cinekt.catalog.application.internal.queryservices;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Movie;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllMoviesForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllMoviesQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetMovieByIdForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetMovieBySlugQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetUpcomingMoviesQuery;
import com.jacobo.cinekt.catalog.domain.services.MovieQueryService;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.MovieRepository;

@Service
public class MovieQueryServiceImpl implements MovieQueryService {

    private final MovieRepository movieRepository;

    public MovieQueryServiceImpl(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Override
    public List<Movie> handle(GetAllMoviesQuery query) {
        if (query.featured() == null) {
            return movieRepository.findAllByActiveTrueOrderByReleaseDateDesc();
        }
        return movieRepository.findAllByActiveTrueAndFeaturedOrderByReleaseDateDesc(query.featured());
    }

    @Override
    public List<Movie> handle(GetUpcomingMoviesQuery query) {
        return movieRepository.findAllByActiveTrueAndUpcomingTrueOrderByReleaseDateAsc();
    }

    @Override
    public Optional<Movie> handle(GetMovieBySlugQuery query) {
        return movieRepository.findBySlugAndActiveTrue(query.slug());
    }

    @Override
    public List<Movie> handle(GetAllMoviesForAdministrationQuery query) {
        if (query.active() == null) {
            return movieRepository.findAllByOrderByTitleAsc();
        }
        return movieRepository.findAllByActiveOrderByTitleAsc(query.active());
    }

    @Override
    public Optional<Movie> handle(GetMovieByIdForAdministrationQuery query) {
        return movieRepository.findById(query.movieId());
    }
}
