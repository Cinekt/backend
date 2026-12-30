package com.jacobo.cinekt.catalog.domain.model.valueobjects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.jacobo.cinekt.shared.domain.model.exceptions.InvalidRequestException;

class SeatLayoutTest {

    @Test
    void aLayoutCannotPlaceTwoSeatsInTheSameRowAndColumn() {
        // Arrange
        var placements = List.of(
                new SeatPlacement(1, 1, SeatType.REGULAR),
                new SeatPlacement(1, 1, SeatType.VIP));

        // Act
        var thrown = catchThrowable(() -> new SeatLayout(placements));

        // Assert
        assertThat(thrown).isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void aSeatBeyondTheLastAllowedRowIsRejected() {
        // Arrange
        var placements = List.of(new SeatPlacement(SeatLayout.MAX_ROWS + 1, 1, SeatType.REGULAR));

        // Act
        var thrown = catchThrowable(() -> new SeatLayout(placements));

        // Assert
        assertThat(thrown).isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void aLayoutWithoutSeatsIsRejected() {
        // Act
        var thrown = catchThrowable(() -> new SeatLayout(List.of()));

        // Assert
        assertThat(thrown).isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void gapsBetweenSeatsAreAllowedBecauseTheyAreAisles() {
        // Arrange
        var placements = List.of(
                new SeatPlacement(1, 1, SeatType.REGULAR),
                new SeatPlacement(1, 3, SeatType.REGULAR));

        // Act
        var layout = new SeatLayout(placements);

        // Assert
        assertThat(layout.placements()).hasSize(2);
    }
}
