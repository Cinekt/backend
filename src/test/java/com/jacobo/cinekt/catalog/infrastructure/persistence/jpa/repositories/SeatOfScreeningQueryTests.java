package com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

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
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatLayout;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatPlacement;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatType;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.Slug;

@SpringBootTest
@Transactional
class SeatOfScreeningQueryTests {

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private CinemaRepository cinemaRepository;

    @Autowired
    private ScreenRepository screenRepository;

    @Autowired
    private ScreeningRepository screeningRepository;

    private Screening screeningInSalaOne;
    private Screen salaOne;
    private Screen salaTwo;

    @BeforeEach
    void scheduleAScreeningInSalaOne() {
        var cinema = cinemaRepository.save(new Cinema(new CinemaDetails("Seat Query Test Cinema", "Address", null)));
        salaOne = screenWithOneSeat(cinema, "Sala 1");
        salaTwo = screenWithOneSeat(cinema, "Sala 2");
        var details = new MovieDetails("Seat Query Test Movie", "Synopsis", 120, "PG", "Drama", null, "Director",
                "Cast", LocalDate.of(2026, 1, 1), false, false);
        var movie = movieRepository.save(new Movie(details, Slug.from("Seat Query Test Movie")));
        screeningInSalaOne = screeningRepository.save(
                new Screening(movie, salaOne, Instant.parse("2030-01-10T20:00:00Z"), ScreeningFormat.TWO_D));
    }

    @Test
    void aSeatOfTheScreenOfTheScreeningIsFound() {
        // Act
        var seat = screeningRepository.findSeatOfScreening(screeningInSalaOne.getId(), salaOne.getSeats().get(0).getId());

        // Assert
        assertThat(seat).isPresent();
    }

    @Test
    void aSeatOfAnotherScreenIsNotFoundForTheScreening() {
        // Act
        var seat = screeningRepository.findSeatOfScreening(screeningInSalaOne.getId(), salaTwo.getSeats().get(0).getId());

        // Assert
        assertThat(seat).isEmpty();
    }

    private Screen screenWithOneSeat(Cinema cinema, String name) {
        var screen = new Screen(cinema, new ScreenDetails(name));
        screen.applyLayout(new SeatLayout(List.of(new SeatPlacement(1, 1, SeatType.REGULAR))));
        return screenRepository.saveAndFlush(screen);
    }
}
