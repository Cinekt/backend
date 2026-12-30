package com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Cinema;
import com.jacobo.cinekt.catalog.domain.model.aggregates.Movie;
import com.jacobo.cinekt.catalog.domain.model.aggregates.Screen;
import com.jacobo.cinekt.catalog.domain.model.aggregates.Screening;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.CinemaDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.MovieDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreenDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreeningFormat;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.Slug;

@SpringBootTest
@Transactional
class NowShowingQueryTests {

    private static final Instant NOW = Instant.parse("2030-01-10T17:00:00Z");

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private CinemaRepository cinemaRepository;

    @Autowired
    private ScreenRepository screenRepository;

    @Autowired
    private ScreeningRepository screeningRepository;

    private Movie finishedMovie;
    private Movie movieInBothCinemas;
    private Movie movieOnlyInSouthCinema;
    private Cinema northCinema;

    @BeforeEach
    void scheduleScreeningsInTwoCinemas() {
        northCinema = cinemaRepository.save(new Cinema(new CinemaDetails("Now Showing Test North", "Address", null)));
        var southCinema = cinemaRepository.save(new Cinema(new CinemaDetails("Now Showing Test South", "Address", null)));
        var northScreen = screenRepository.save(new Screen(northCinema, new ScreenDetails("Sala 1")));
        var southScreen = screenRepository.save(new Screen(southCinema, new ScreenDetails("Sala 1")));

        finishedMovie = movieRepository.save(movieTitled("Now Showing Test Finished"));
        movieInBothCinemas = movieRepository.save(movieTitled("Now Showing Test Both Cinemas"));
        movieOnlyInSouthCinema = movieRepository.save(movieTitled("Now Showing Test South Only"));

        screeningRepository.save(new Screening(finishedMovie, northScreen, hoursFromNow(-24), ScreeningFormat.TWO_D));
        screeningRepository.save(new Screening(movieInBothCinemas, northScreen, hoursFromNow(4), ScreeningFormat.TWO_D));
        screeningRepository.save(new Screening(movieInBothCinemas, northScreen, hoursFromNow(28), ScreeningFormat.TWO_D));
        screeningRepository.save(new Screening(movieInBothCinemas, southScreen, hoursFromNow(4), ScreeningFormat.THREE_D));
        screeningRepository.save(new Screening(movieOnlyInSouthCinema, southScreen, hoursFromNow(28), ScreeningFormat.TWO_D));
    }

    @Test
    void aMovieWhoseScreeningsAlreadyHappenedIsNotNowShowing() {
        // Act
        var nowShowing = movieRepository.findNowShowing(NOW, null, null);

        // Assert
        assertThat(nowShowing).doesNotContain(finishedMovie);
        assertThat(nowShowing).contains(movieInBothCinemas, movieOnlyInSouthCinema);
    }

    @Test
    void aMovieWithScreeningsInTwoCinemasAppearsOnlyOnce() {
        // Act
        var nowShowing = movieRepository.findNowShowing(NOW, null, null);

        // Assert: three future screenings in two cinemas, a single entry in the listing
        assertThat(nowShowing).filteredOn(movie -> movie.equals(movieInBothCinemas)).hasSize(1);
    }

    @Test
    void filteringByCinemaOnlyReturnsMoviesWithScreeningsInThatCinema() {
        // Act
        var nowShowingInNorth = movieRepository.findNowShowing(NOW, northCinema.getId(), null);

        // Assert
        assertThat(nowShowingInNorth).contains(movieInBothCinemas);
        assertThat(nowShowingInNorth).doesNotContain(movieOnlyInSouthCinema, finishedMovie);
    }

    private static Movie movieTitled(String title) {
        var details = new MovieDetails(title, "Synopsis", 120, "PG", "Drama", null, "Director", "Cast",
                LocalDate.of(2026, 1, 1), false, false);
        return new Movie(details, Slug.from(title));
    }

    private static Instant hoursFromNow(int hours) {
        return NOW.plus(Duration.ofHours(hours));
    }
}
