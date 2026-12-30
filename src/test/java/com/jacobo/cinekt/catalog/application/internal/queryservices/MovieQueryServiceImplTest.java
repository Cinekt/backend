package com.jacobo.cinekt.catalog.application.internal.queryservices;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jacobo.cinekt.catalog.domain.model.queries.GetAllMoviesForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllMoviesQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetMovieBySlugQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetUpcomingMoviesQuery;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.MovieRepository;

@ExtendWith(MockitoExtension.class)
class MovieQueryServiceImplTest {

    @Mock
    private MovieRepository movieRepository;

    private MovieQueryServiceImpl movieQueryService;

    private static final Instant NOW = Instant.parse("2027-01-10T17:00:00Z");

    @BeforeEach
    void setUp() {
        movieQueryService = new MovieQueryServiceImpl(movieRepository, Clock.fixed(NOW, ZoneId.of("America/Lima")));
    }

    @Test
    void aFeaturedFilterOfFalseIsNotTheSameAsNoFilter() {
        // Arrange
        when(movieRepository.findNowShowing(NOW, null, false)).thenReturn(List.of());

        // Act
        movieQueryService.handle(new GetAllMoviesQuery(null, false));

        // Assert
        verify(movieRepository).findNowShowing(NOW, null, false);
        verify(movieRepository, never()).findNowShowing(NOW, null, null);
    }

    @Test
    void theUpcomingSectionOnlyAsksForTheMoviesTheAdminCurated() {
        // Arrange
        when(movieRepository.findAllByActiveTrueAndUpcomingTrueOrderByReleaseDateAsc()).thenReturn(List.of());

        // Act
        movieQueryService.handle(new GetUpcomingMoviesQuery());

        // Assert
        verify(movieRepository).findAllByActiveTrueAndUpcomingTrueOrderByReleaseDateAsc();
        verify(movieRepository, never()).findNowShowing(any(), any(), any());
    }

    @Test
    void thePublicDetailCanOnlyReachActiveMovies() {
        // Arrange
        when(movieRepository.findBySlugAndActiveTrue("the-batman")).thenReturn(Optional.empty());

        // Act
        movieQueryService.handle(new GetMovieBySlugQuery("the-batman"));

        // Assert
        verify(movieRepository).findBySlugAndActiveTrue("the-batman");
    }

    @Test
    void theAdministrativeListingWithoutAFilterIncludesDeactivatedMovies() {
        // Arrange
        when(movieRepository.findAllByOrderByTitleAsc()).thenReturn(List.of());

        // Act
        movieQueryService.handle(new GetAllMoviesForAdministrationQuery(null));

        // Assert
        verify(movieRepository).findAllByOrderByTitleAsc();
        verify(movieRepository, never()).findAllByActiveOrderByTitleAsc(anyBoolean());
    }
}
