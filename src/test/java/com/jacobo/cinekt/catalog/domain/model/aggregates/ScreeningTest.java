package com.jacobo.cinekt.catalog.domain.model.aggregates;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.CinemaDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.MovieDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreenDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreeningFormat;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.Slug;

class ScreeningTest {

    @Test
    void aScreeningEndsAfterTheMovieDurationPlusFifteenMinutesOfCleaning() {
        // Arrange
        var details = new MovieDetails("Dune", "Synopsis", 120, "PG-13", "Sci-Fi", null, "Denis Villeneuve",
                "Timothee Chalamet", LocalDate.of(2026, 1, 1), false, false);
        var movie = new Movie(details, Slug.from("Dune"));
        var screen = new Screen(new Cinema(new CinemaDetails("Cinekt Centro", "Av. Principal 123", null)),
                new ScreenDetails("Sala 1"));
        var start = Instant.parse("2027-01-11T20:00:00Z");

        // Act
        var screening = new Screening(movie, screen, start, ScreeningFormat.TWO_D);

        // Assert
        assertThat(screening.getEndTime()).isEqualTo(Instant.parse("2027-01-11T22:15:00Z"));
    }
}
