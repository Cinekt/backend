package com.jacobo.cinekt.catalog.application.internal.queryservices;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

    @BeforeEach
    void setUp() {
        movieQueryService = new MovieQueryServiceImpl(movieRepository);
    }

    @Test
    void aFeaturedFilterOfFalseIsNotTheSameAsNoFilter() {
        // Arrange
        when(movieRepository.findAllByActiveTrueAndFeaturedOrderByReleaseDateDesc(false)).thenReturn(List.of());

        // Act
        movieQueryService.handle(new GetAllMoviesQuery(false));

        // Assert
        verify(movieRepository).findAllByActiveTrueAndFeaturedOrderByReleaseDateDesc(false);
        verify(movieRepository, never()).findAllByActiveTrueOrderByReleaseDateDesc();
    }

    @Test
    void theUpcomingSectionOnlyAsksForTheMoviesTheAdminCurated() {
        // Arrange
        when(movieRepository.findAllByActiveTrueAndUpcomingTrueOrderByReleaseDateAsc()).thenReturn(List.of());

        // Act
        movieQueryService.handle(new GetUpcomingMoviesQuery());

        // Assert
        verify(movieRepository).findAllByActiveTrueAndUpcomingTrueOrderByReleaseDateAsc();
        verify(movieRepository, never()).findAllByActiveTrueOrderByReleaseDateDesc();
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
