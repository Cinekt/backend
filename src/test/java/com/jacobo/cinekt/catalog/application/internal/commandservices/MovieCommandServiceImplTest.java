package com.jacobo.cinekt.catalog.application.internal.commandservices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Movie;
import com.jacobo.cinekt.catalog.domain.model.commands.CreateMovieCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.DeactivateMovieCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.ReactivateMovieCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.UpdateMovieCommand;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.MovieDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.Slug;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.MovieRepository;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class MovieCommandServiceImplTest {

    private static final Long MOVIE_ID = 1L;

    @Mock
    private MovieRepository movieRepository;

    private MovieCommandServiceImpl movieCommandService;

    @BeforeEach
    void setUp() {
        movieCommandService = new MovieCommandServiceImpl(movieRepository);
    }

    @Test
    void deletingAMovieMarksItInactiveInsteadOfRemovingTheRow() {
        // Arrange
        var movie = movieTitled("Interstellar");
        when(movieRepository.findById(MOVIE_ID)).thenReturn(Optional.of(movie));

        // Act
        movieCommandService.handle(new DeactivateMovieCommand(MOVIE_ID));

        // Assert
        assertThat(movie.isActive()).isFalse();
        verify(movieRepository).save(movie);
        verify(movieRepository, never()).delete(any());
        verify(movieRepository, never()).deleteById(any());
    }

    @Test
    void aDeactivatedMovieCanStillBeEditedWithoutComingBackToTheCatalog() {
        // Arrange
        var movie = movieTitled("Interstellar");
        movie.deactivate();
        when(movieRepository.findById(MOVIE_ID)).thenReturn(Optional.of(movie));

        // Act
        movieCommandService.handle(new UpdateMovieCommand(MOVIE_ID, detailsOf("Interstellar Remastered")));

        // Assert
        assertThat(movie.getTitle()).isEqualTo("Interstellar Remastered");
        assertThat(movie.isActive()).isFalse();
    }

    @Test
    void editingAMovieThatDoesNotExistIsRejected() {
        // Arrange
        when(movieRepository.findById(MOVIE_ID)).thenReturn(Optional.empty());

        // Act
        var thrown = catchThrowable(
                () -> movieCommandService.handle(new UpdateMovieCommand(MOVIE_ID, detailsOf("Interstellar"))));

        // Assert
        assertThat(thrown).isInstanceOf(ResourceNotFoundException.class);
        verify(movieRepository, never()).save(any());
    }

    @Test
    void reactivatingADeletedMoviePutsItBackInTheCatalog() {
        // Arrange
        var movie = movieTitled("Interstellar");
        movie.deactivate();
        when(movieRepository.findById(MOVIE_ID)).thenReturn(Optional.of(movie));

        // Act
        movieCommandService.handle(new ReactivateMovieCommand(MOVIE_ID));

        // Assert
        assertThat(movie.isActive()).isTrue();
        verify(movieRepository).save(movie);
    }

    @Test
    void aSecondMovieWithTheSameTitleIsGivenItsReleaseYearInTheSlug() {
        // Arrange
        when(movieRepository.existsBySlug("interstellar")).thenReturn(true);
        when(movieRepository.existsBySlug("interstellar-2014")).thenReturn(false);
        when(movieRepository.save(any(Movie.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        var movie = movieCommandService.handle(new CreateMovieCommand(detailsOf("Interstellar")));

        // Assert
        assertThat(movie.getSlug()).isEqualTo("interstellar-2014");
    }

    @Test
    void aMovieTitledUpcomingDoesNotStealTheUpcomingRoute() {
        // Arrange
        when(movieRepository.existsBySlug("upcoming-2014")).thenReturn(false);
        when(movieRepository.save(any(Movie.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        var movie = movieCommandService.handle(new CreateMovieCommand(detailsOf("Upcoming")));

        // Assert
        assertThat(movie.getSlug()).isEqualTo("upcoming-2014");
    }

    @Test
    void editingAMovieNeverChangesItsPublicSlug() {
        // Arrange
        var movie = movieTitled("Interstellar");
        when(movieRepository.findById(MOVIE_ID)).thenReturn(Optional.of(movie));

        // Act
        movieCommandService.handle(new UpdateMovieCommand(MOVIE_ID, detailsOf("Interstellar Remastered")));

        // Assert
        assertThat(movie.getTitle()).isEqualTo("Interstellar Remastered");
        assertThat(movie.getSlug()).isEqualTo("interstellar");
    }

    private Movie movieTitled(String title) {
        return new Movie(detailsOf(title), Slug.from(title));
    }

    private MovieDetails detailsOf(String title) {
        return new MovieDetails(title, "A synopsis", 169, "PG-13", "Sci-Fi", "posters/interstellar.jpg",
                "Christopher Nolan", "Matthew McConaughey, Anne Hathaway", LocalDate.of(2014, 11, 7), true, false);
    }
}
