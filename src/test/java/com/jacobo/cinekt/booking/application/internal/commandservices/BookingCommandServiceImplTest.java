package com.jacobo.cinekt.booking.application.internal.commandservices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.AdditionalAnswers.returnsFirstArg;

import java.math.BigDecimal;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import com.jacobo.cinekt.booking.application.internal.outboundservices.acl.ExternalCatalogService;
import com.jacobo.cinekt.booking.domain.model.aggregates.Booking;
import com.jacobo.cinekt.booking.domain.model.commands.CreateBookingCommand;
import com.jacobo.cinekt.booking.domain.model.commands.ReleaseBookingCommand;
import com.jacobo.cinekt.booking.domain.model.commands.ReleaseExpiredBookingsCommand;
import com.jacobo.cinekt.booking.domain.model.valueobjects.BookingStatus;
import com.jacobo.cinekt.booking.domain.model.valueobjects.SeatHold;
import com.jacobo.cinekt.booking.infrastructure.persistence.jpa.repositories.BookingRepository;
import com.jacobo.cinekt.booking.infrastructure.persistence.jpa.repositories.BookingSeatRepository;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceConflictException;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class BookingCommandServiceImplTest {

    private static final Long SCREENING_ID = 88L;
    private static final Long SEAT_ID = 501L;
    private static final Long ANA = 1L;
    private static final Long BRUNO = 2L;
    private static final Instant NOW = Instant.parse("2027-01-11T20:00:00Z");

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private BookingSeatRepository bookingSeatRepository;

    @Mock
    private ExternalCatalogService externalCatalogService;

    private BookingCommandServiceImpl bookingCommandService;

    @BeforeEach
    void setUp() {
        bookingCommandService = new BookingCommandServiceImpl(bookingRepository, bookingSeatRepository,
                externalCatalogService, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldRejectASeatThatSomeoneElseIsHolding() {
        // Arrange: Bruno holds seat 501 since one minute ago
        givenTheSeatCosts("18.00");
        var brunosHold = new Booking(SCREENING_ID, BRUNO, List.of(seatAt("18.00")), NOW.minusSeconds(60));
        when(bookingSeatRepository.findAllByScreeningIdAndSeatIdIn(eq(SCREENING_ID), anyList()))
                .thenReturn(brunosHold.getSeats());

        // Act
        var thrown = catchThrowable(() -> bookingCommandService.handle(anaBooksSeat501()));

        // Assert
        assertThat(thrown).isInstanceOf(ResourceConflictException.class).hasMessageContaining("501");
    }

    @Test
    void shouldReleaseAnExpiredHoldAndGiveTheSeatToTheNewCustomer() {
        // Arrange: Bruno's hold on seat 501 started 6 minutes ago, so it expired a minute ago
        givenTheSeatCosts("18.00");
        var brunosExpiredHold = new Booking(SCREENING_ID, BRUNO, List.of(seatAt("18.00")), NOW.minusSeconds(360));
        when(bookingSeatRepository.findAllByScreeningIdAndSeatIdIn(eq(SCREENING_ID), anyList()))
                .thenReturn(List.copyOf(brunosExpiredHold.getSeats()));
        when(bookingRepository.saveAndFlush(any(Booking.class))).then(returnsFirstArg());

        // Act
        var anasBooking = bookingCommandService.handle(anaBooksSeat501());

        // Assert
        assertThat(brunosExpiredHold.getStatus()).isEqualTo(BookingStatus.RELEASED);
        assertThat(anasBooking.getStatus()).isEqualTo(BookingStatus.HELD);
    }

    @Test
    void shouldRejectASecondHoldOfTheSameUserOnTheSameScreening() {
        // Arrange: Ana already has seats on hold for this screening
        when(bookingRepository.existsByUserIdAndScreeningIdAndStatusAndHoldExpiresAtAfter(ANA, SCREENING_ID,
                BookingStatus.HELD, NOW)).thenReturn(true);

        // Act
        var thrown = catchThrowable(() -> bookingCommandService.handle(anaBooksSeat501()));

        // Assert
        assertThat(thrown).isInstanceOf(ResourceConflictException.class);
    }

    @Test
    void shouldTurnTheUniqueConstraintViolationIntoAConflict() {
        // Arrange: both customers passed the previous check at the same time and the database stops the second one
        givenTheSeatCosts("18.00");
        var duplicate = new SQLIntegrityConstraintViolationException(
                "Duplicate entry '88-501' for key 'booking_seats.uk_booking_seats_screening_seat'");
        when(bookingRepository.saveAndFlush(any(Booking.class)))
                .thenThrow(new DataIntegrityViolationException("could not execute statement", duplicate));

        // Act
        var thrown = catchThrowable(() -> bookingCommandService.handle(anaBooksSeat501()));

        // Assert
        assertThat(thrown).isInstanceOf(ResourceConflictException.class);
    }

    @Test
    void shouldNotLetAUserReleaseSomeoneElsesBooking() {
        // Arrange: booking 7 belongs to Bruno, so it is not found among Ana's bookings
        when(bookingRepository.findByIdAndUserId(7L, ANA)).thenReturn(Optional.empty());

        // Act
        var thrown = catchThrowable(() -> bookingCommandService.handle(new ReleaseBookingCommand(ANA, 7L)));

        // Assert
        assertThat(thrown).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldReleaseEveryExpiredHold() {
        // Arrange
        var expiredHold = new Booking(SCREENING_ID, BRUNO, List.of(seatAt("18.00")), NOW.minusSeconds(360));
        when(bookingRepository.findAllByStatusAndHoldExpiresAtLessThanEqual(BookingStatus.HELD, NOW))
                .thenReturn(List.of(expiredHold));

        // Act
        var released = bookingCommandService.handle(new ReleaseExpiredBookingsCommand());

        // Assert
        assertThat(released).isEqualTo(1);
        assertThat(expiredHold.getStatus()).isEqualTo(BookingStatus.RELEASED);
        assertThat(expiredHold.getSeats()).isEmpty();
    }

    private void givenTheSeatCosts(String price) {
        when(externalCatalogService.priceSeats(SCREENING_ID, List.of(SEAT_ID)))
                .thenReturn(List.of(seatAt(price)));
    }

    private static CreateBookingCommand anaBooksSeat501() {
        return new CreateBookingCommand(ANA, SCREENING_ID, List.of(SEAT_ID));
    }

    private static SeatHold seatAt(String price) {
        return new SeatHold(SEAT_ID, new BigDecimal(price));
    }
}
