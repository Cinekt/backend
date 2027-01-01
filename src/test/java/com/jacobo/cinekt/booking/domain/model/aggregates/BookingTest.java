package com.jacobo.cinekt.booking.domain.model.aggregates;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.LongStream;

import org.junit.jupiter.api.Test;

import com.jacobo.cinekt.booking.domain.model.valueobjects.BookingStatus;
import com.jacobo.cinekt.booking.domain.model.valueobjects.SeatHold;
import com.jacobo.cinekt.shared.domain.model.exceptions.InvalidRequestException;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceConflictException;

class BookingTest {

    private static final Long SCREENING_ID = 88L;
    private static final Long USER_ID = 7L;
    private static final Instant NOW = Instant.parse("2027-01-11T20:00:00Z");

    @Test
    void shouldHoldTheSeatsForFiveMinutes() {
        // Act
        var booking = new Booking(SCREENING_ID, USER_ID, List.of(seat(501L, "18.00")), NOW);

        // Assert
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.HELD);
        assertThat(booking.getHoldExpiresAt()).isEqualTo(Instant.parse("2027-01-11T20:05:00Z"));
        assertThat(booking.getSeats()).hasSize(1);
    }

    @Test
    void shouldRejectMoreThanTenSeats() {
        // Arrange
        var elevenSeats = LongStream.rangeClosed(1, 11)
                .mapToObj(seatId -> seat(seatId, "18.00"))
                .toList();

        // Act & Assert
        assertThatThrownBy(() -> new Booking(SCREENING_ID, USER_ID, elevenSeats, NOW))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void shouldRejectTheSameSeatTwice() {
        // Arrange
        var repeatedSeat = List.of(seat(501L, "18.00"), seat(501L, "18.00"));

        // Act & Assert
        assertThatThrownBy(() -> new Booking(SCREENING_ID, USER_ID, repeatedSeat, NOW))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void shouldConfirmAHeldBookingBeforeItExpires() {
        // Arrange
        var booking = new Booking(SCREENING_ID, USER_ID, List.of(seat(501L, "18.00")), NOW);

        // Act
        booking.confirm(NOW.plusSeconds(60));

        // Assert
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void shouldNotConfirmABookingWhoseHoldHasExpired() {
        // Arrange
        var booking = new Booking(SCREENING_ID, USER_ID, List.of(seat(501L, "18.00")), NOW);
        var sixMinutesLater = NOW.plusSeconds(6 * 60);

        // Act & Assert
        assertThatThrownBy(() -> booking.confirm(sixMinutesLater)).isInstanceOf(ResourceConflictException.class);
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.HELD);
    }

    @Test
    void shouldReleaseAHeldBookingAndFreeItsSeats() {
        // Arrange
        var booking = new Booking(SCREENING_ID, USER_ID, List.of(seat(501L, "18.00"), seat(502L, "18.00")), NOW);

        // Act
        booking.release();

        // Assert
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.RELEASED);
        assertThat(booking.getSeats()).isEmpty();
    }

    @Test
    void shouldNotConfirmAReleasedBooking() {
        // Arrange
        var booking = new Booking(SCREENING_ID, USER_ID, List.of(seat(501L, "18.00")), NOW);
        booking.release();

        // Act & Assert
        assertThatThrownBy(() -> booking.confirm(NOW)).isInstanceOf(ResourceConflictException.class);
    }

    @Test
    void shouldAddUpThePriceOfEverySeat() {
        // Arrange
        var booking = new Booking(SCREENING_ID, USER_ID, List.of(seat(501L, "18.00"), seat(502L, "28.00")), NOW);

        // Act
        var total = booking.total();

        // Assert
        assertThat(total).isEqualByComparingTo("46.00");
    }

    private static SeatHold seat(Long seatId, String price) {
        return new SeatHold(seatId, new BigDecimal(price));
    }
}
