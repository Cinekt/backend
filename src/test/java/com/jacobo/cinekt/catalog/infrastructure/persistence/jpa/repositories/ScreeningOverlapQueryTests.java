package com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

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
class ScreeningOverlapQueryTests {

    private static final ZoneId LIMA = ZoneId.of("America/Lima");

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private CinemaRepository cinemaRepository;

    @Autowired
    private ScreenRepository screenRepository;

    @Autowired
    private ScreeningRepository screeningRepository;

    private Screen screen;

    @BeforeEach
    void scheduleAScreeningFromThreeToFiveFifteen() {
        var details = new MovieDetails("Overlap Query Test Movie", "Synopsis", 120, "PG", "Drama", null, "Director",
                "Cast", LocalDate.of(2026, 1, 1), false, false);
        var movie = movieRepository.save(new Movie(details, Slug.from("Overlap Query Test Movie")));
        var cinema = cinemaRepository.save(new Cinema(new CinemaDetails("Overlap Query Test Cinema", "Address", null)));
        screen = screenRepository.save(new Screen(cinema, new ScreenDetails("Sala 1")));
        screeningRepository.save(new Screening(movie, screen, limaTime(15, 0), ScreeningFormat.TWO_D));
    }

    @Test
    void aTimeRangeThatCrossesTheExistingScreeningIsReportedAsOverlapping() {
        // Act: 16:00 - 18:15 crosses the existing 15:00 - 17:15
        var overlapping = screeningRepository.findOverlappingScreenings(screen.getId(), limaTime(16, 0), limaTime(18, 15));

        // Assert
        assertThat(overlapping).hasSize(1);
    }

    @Test
    void aScreeningThatStartsExactlyWhenTheOtherEndsDoesNotOverlap() {
        // Act: 17:15 - 19:30 starts right when the existing one ends
        var overlapping = screeningRepository.findOverlappingScreenings(screen.getId(), limaTime(17, 15), limaTime(19, 30));

        // Assert
        assertThat(overlapping).isEmpty();
    }

    private static Instant limaTime(int hour, int minute) {
        return LocalDateTime.of(2030, 1, 10, hour, minute).atZone(LIMA).toInstant();
    }
}
