package com.jacobo.cinekt.booking.application.internal.commandservices;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jacobo.cinekt.booking.application.internal.outboundservices.acl.ExternalCatalogService;
import com.jacobo.cinekt.booking.domain.model.aggregates.Booking;
import com.jacobo.cinekt.booking.domain.model.commands.CreateBookingCommand;
import com.jacobo.cinekt.booking.domain.model.commands.ReleaseBookingCommand;
import com.jacobo.cinekt.booking.domain.model.commands.ReleaseExpiredBookingsCommand;
import com.jacobo.cinekt.booking.domain.model.entities.BookingSeat;
import com.jacobo.cinekt.booking.domain.model.valueobjects.BookingStatus;
import com.jacobo.cinekt.booking.domain.services.BookingCommandService;
import com.jacobo.cinekt.booking.infrastructure.persistence.jpa.repositories.BookingRepository;
import com.jacobo.cinekt.booking.infrastructure.persistence.jpa.repositories.BookingSeatRepository;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceConflictException;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceNotFoundException;

@Service
public class BookingCommandServiceImpl implements BookingCommandService {

    static final String SEAT_TAKEN_CONSTRAINT = "uk_booking_seats_screening_seat";

    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final ExternalCatalogService externalCatalogService;
    private final Clock clock;

    public BookingCommandServiceImpl(BookingRepository bookingRepository,
            BookingSeatRepository bookingSeatRepository, ExternalCatalogService externalCatalogService, Clock clock) {
        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;
        this.externalCatalogService = externalCatalogService;
        this.clock = clock;
    }

    @Override
    @Transactional
    public Booking handle(CreateBookingCommand command) {
        var now = clock.instant();
        externalCatalogService.checkScreeningIsOnSale(command.screeningId());
        if (bookingRepository.existsByUserIdAndScreeningIdAndStatusAndHoldExpiresAtAfter(command.userId(),
                command.screeningId(), BookingStatus.HELD, now)) {
            throw new ResourceConflictException("You already have seats on hold for screening "
                    + command.screeningId() + "; pay for them or release them first");
        }
        var holds = externalCatalogService.priceSeats(command.screeningId(), command.seatIds());
        var booking = new Booking(command.screeningId(), command.userId(), holds, now);
        rejectTakenSeatsAndReleaseExpiredHolds(command);
        try {
            return bookingRepository.saveAndFlush(booking);
        } catch (DataIntegrityViolationException exception) {
            if (isSeatTakenViolation(exception)) {
                throw new ResourceConflictException(
                        "One of the selected seats was taken a moment ago; please choose again");
            }
            throw exception;
        }
    }

    @Override
    @Transactional
    public void handle(ReleaseBookingCommand command) {
        var booking = bookingRepository.findByIdAndUserId(command.bookingId(), command.userId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking " + command.bookingId() + " was not found"));
        booking.release();
        bookingRepository.save(booking);
    }

    @Override
    @Transactional
    public int handle(ReleaseExpiredBookingsCommand command) {
        var expired = bookingRepository.findAllByStatusAndHoldExpiresAtLessThanEqual(BookingStatus.HELD,
                clock.instant());
        expired.forEach(Booking::release);
        bookingRepository.saveAll(expired);
        return expired.size();
    }

    private void rejectTakenSeatsAndReleaseExpiredHolds(CreateBookingCommand command) {
        var now = clock.instant();
        var taken = bookingSeatRepository.findAllByScreeningIdAndSeatIdIn(command.screeningId(), command.seatIds());
        var expiredBookings = new ArrayList<Booking>();
        var occupiedSeatIds = new ArrayList<Long>();
        for (BookingSeat seat : taken) {
            var owner = seat.getBooking();
            if (owner.isExpired(now)) {
                if (!expiredBookings.contains(owner)) {
                    expiredBookings.add(owner);
                }
            } else {
                occupiedSeatIds.add(seat.getSeatId());
            }
        }
        if (!occupiedSeatIds.isEmpty()) {
            throw new ResourceConflictException("Seats " + joined(occupiedSeatIds) + " are already taken");
        }
        expiredBookings.forEach(Booking::release);
        bookingRepository.saveAllAndFlush(expiredBookings);
    }

    private static boolean isSeatTakenViolation(DataIntegrityViolationException exception) {
        var cause = exception.getMostSpecificCause().getMessage();
        return cause != null && cause.contains(SEAT_TAKEN_CONSTRAINT);
    }

    private static String joined(List<Long> seatIds) {
        return seatIds.stream().sorted().map(String::valueOf).collect(Collectors.joining(", "));
    }
}
