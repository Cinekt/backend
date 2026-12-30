package com.jacobo.cinekt.catalog.domain.model.aggregates;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.jacobo.cinekt.catalog.domain.model.commands.CreateScreenCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.ReplaceScreenLayoutCommand;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.CinemaDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreenDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatLayout;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatPlacement;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatType;
import com.jacobo.cinekt.catalog.domain.services.ScreenCommandService;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.CinemaRepository;

/**
 * Guards against Hibernate's flush order: inserts run before orphan deletes, so replacing a layout
 * with seats in the same positions would collide with uk_seats_screen_row_column unless the old
 * seats are flushed away first.
 */
@SpringBootTest
@Transactional
class ScreenLayoutReplacementTests {

    @Autowired
    private CinemaRepository cinemaRepository;

    @Autowired
    private ScreenCommandService screenCommandService;

    @Test
    void replacingALayoutWithTheSamePositionsDoesNotCollideWithTheUniqueConstraint() {
        // Arrange
        var cinema = cinemaRepository.save(
                new Cinema(new CinemaDetails("Layout Replacement Test Cinema", "Test address", null)));
        var screen = screenCommandService.handle(new CreateScreenCommand(cinema.getId(), new ScreenDetails("Sala 1")));
        screenCommandService.handle(new ReplaceScreenLayoutCommand(screen.getId(), layoutOf(SeatType.REGULAR)));

        // Act
        var replaced = screenCommandService.handle(
                new ReplaceScreenLayoutCommand(screen.getId(), layoutOf(SeatType.VIP)));

        // Assert
        assertThat(replaced.getSeats()).hasSize(2);
        assertThat(replaced.getSeats()).allMatch(seat -> seat.getSeatType() == SeatType.VIP);
        assertThat(replaced.getSeats()).allMatch(seat -> seat.getId() != null);
    }

    private SeatLayout layoutOf(SeatType seatType) {
        return new SeatLayout(List.of(
                new SeatPlacement(1, 1, seatType),
                new SeatPlacement(1, 2, seatType)));
    }
}
