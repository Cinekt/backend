package com.jacobo.cinekt.catalog.application.internal.commandservices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Cinema;
import com.jacobo.cinekt.catalog.domain.model.aggregates.Movie;
import com.jacobo.cinekt.catalog.domain.model.aggregates.Screen;
import com.jacobo.cinekt.catalog.domain.model.aggregates.Screening;
import com.jacobo.cinekt.catalog.domain.model.commands.CreateScreeningCommand;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.CinemaDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.MovieDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreenDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreeningFormat;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.Slug;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.FormatPriceRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.MovieRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.ScreenRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.ScreeningRepository;
import com.jacobo.cinekt.shared.domain.model.exceptions.InvalidRequestException;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceConflictException;

@ExtendWith(MockitoExtension.class)
class ScreeningCommandServiceImplTest {

    private static final ZoneId LIMA = ZoneId.of("America/Lima");
    private static final Long MOVIE_ID = 1L;
    private static final Long SCREEN_ID = 10L;

    @Mock
    private ScreeningRepository screeningRepository;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private ScreenRepository screenRepository;

    @Mock
    private FormatPriceRepository formatPriceRepository;

    private ScreeningCommandServiceImpl screeningCommandService;

    @BeforeEach
    void setUp() {
        var now = limaTime(2027, 1, 10, 12, 0);
        screeningCommandService = new ScreeningCommandServiceImpl(screeningRepository, movieRepository,
                screenRepository, formatPriceRepository, Clock.fixed(now, LIMA));
    }

    @Test
    void aScreeningInAFormatTheCinemaHasNoPriceForIsRejected() {
        // Arrange
        givenMovieAndScreen(movieLasting(120), activeScreen());
        when(formatPriceRepository.existsByCinemaIdAndFormat(any(), eq(ScreeningFormat.FOUR_DX))).thenReturn(false);

        // Act
        var thrown = catchThrowable(() -> screeningCommandService.handle(
                new CreateScreeningCommand(MOVIE_ID, SCREEN_ID, limaTime(2027, 1, 11, 15, 0), ScreeningFormat.FOUR_DX)));

        // Assert
        assertThat(thrown).isInstanceOf(InvalidRequestException.class);
        verify(screeningRepository, never()).save(any());
    }

    @Test
    void aScreeningThatOverlapsAnotherInTheSameScreenIsRejected() {
        // Arrange: Sala 1 already has a 15:00 screening; a new one at 16:00 would cross it
        var movie = movieLasting(120);
        var screen = activeScreen();
        givenMovieAndScreen(movie, screen);
        givenTheCinemaHasAPriceForEveryFormat();
        var existing = new Screening(movie, screen, limaTime(2027, 1, 11, 15, 0), ScreeningFormat.TWO_D);
        when(screeningRepository.findOverlappingScreenings(eq(SCREEN_ID), any(), any())).thenReturn(List.of(existing));

        // Act
        var thrown = catchThrowable(() -> screeningCommandService.handle(
                new CreateScreeningCommand(MOVIE_ID, SCREEN_ID, limaTime(2027, 1, 11, 16, 0), ScreeningFormat.TWO_D)));

        // Assert
        assertThat(thrown).isInstanceOf(ResourceConflictException.class);
        verify(screeningRepository, never()).save(any());
    }

    @Test
    void aScreeningThatDoesNotCrossAnyOtherIsAccepted() {
        // Arrange
        givenMovieAndScreen(movieLasting(120), activeScreen());
        givenTheCinemaHasAPriceForEveryFormat();
        when(screeningRepository.findOverlappingScreenings(eq(SCREEN_ID), any(), any())).thenReturn(List.of());
        when(screeningRepository.save(any(Screening.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        var screening = screeningCommandService.handle(
                new CreateScreeningCommand(MOVIE_ID, SCREEN_ID, limaTime(2027, 1, 11, 18, 0), ScreeningFormat.THREE_D));

        // Assert
        assertThat(screening.getFormat()).isEqualTo(ScreeningFormat.THREE_D);
        verify(screeningRepository).save(screening);
    }

    @Test
    void aScreeningCannotStartInThePast() {
        // Arrange: the fixed clock says it is 10/01/2027 12:00 in Lima
        givenMovieAndScreen(movieLasting(120), activeScreen());

        // Act
        var thrown = catchThrowable(() -> screeningCommandService.handle(
                new CreateScreeningCommand(MOVIE_ID, SCREEN_ID, limaTime(2027, 1, 10, 11, 0), ScreeningFormat.TWO_D)));

        // Assert
        assertThat(thrown).isInstanceOf(InvalidRequestException.class);
        verify(screeningRepository, never()).save(any());
    }

    @Test
    void aDeactivatedMovieCannotBeScheduled() {
        // Arrange
        var movie = movieLasting(120);
        movie.deactivate();
        givenMovieAndScreen(movie, activeScreen());

        // Act
        var thrown = catchThrowable(() -> screeningCommandService.handle(
                new CreateScreeningCommand(MOVIE_ID, SCREEN_ID, limaTime(2027, 1, 11, 15, 0), ScreeningFormat.TWO_D)));

        // Assert
        assertThat(thrown).isInstanceOf(InvalidRequestException.class);
        verify(screeningRepository, never()).save(any());
    }

    private void givenMovieAndScreen(Movie movie, Screen screen) {
        when(movieRepository.findById(MOVIE_ID)).thenReturn(Optional.of(movie));
        when(screenRepository.findById(SCREEN_ID)).thenReturn(Optional.of(screen));
    }

    private void givenTheCinemaHasAPriceForEveryFormat() {
        when(formatPriceRepository.existsByCinemaIdAndFormat(any(), any())).thenReturn(true);
    }

    private Movie movieLasting(int minutes) {
        var details = new MovieDetails("Dune", "Synopsis", minutes, "PG-13", "Sci-Fi", null, "Denis Villeneuve",
                "Timothee Chalamet", LocalDate.of(2026, 1, 1), false, false);
        return new Movie(details, Slug.from("Dune"));
    }

    private Screen activeScreen() {
        var cinema = new Cinema(new CinemaDetails("Cinekt Centro", "Av. Principal 123, Lima", null));
        return new Screen(cinema, new ScreenDetails("Sala 1"));
    }

    private static Instant limaTime(int year, int month, int day, int hour, int minute) {
        return LocalDateTime.of(year, month, day, hour, minute).atZone(LIMA).toInstant();
    }
}
