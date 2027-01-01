package com.jacobo.cinekt.catalog.application.acl;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.Comparator;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Screening;
import com.jacobo.cinekt.catalog.domain.model.aggregates.SeatTypeSurcharge;
import com.jacobo.cinekt.catalog.domain.model.entities.Seat;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.FormatPriceRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.ScreeningRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.SeatTypeSurchargeRepository;
import com.jacobo.cinekt.catalog.interfaces.acl.CatalogQueryFacade;
import com.jacobo.cinekt.catalog.interfaces.acl.ScreeningSeat;
import com.jacobo.cinekt.catalog.interfaces.acl.ScreeningSeatMap;
import com.jacobo.cinekt.catalog.interfaces.acl.TicketPrice;
import com.jacobo.cinekt.shared.domain.model.exceptions.InvalidRequestException;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceNotFoundException;

@Service
public class CatalogQueryFacadeImpl implements CatalogQueryFacade {

    private final ScreeningRepository screeningRepository;
    private final FormatPriceRepository formatPriceRepository;
    private final SeatTypeSurchargeRepository seatTypeSurchargeRepository;
    private final Clock clock;

    public CatalogQueryFacadeImpl(ScreeningRepository screeningRepository,
            FormatPriceRepository formatPriceRepository, SeatTypeSurchargeRepository seatTypeSurchargeRepository,
            Clock clock) {
        this.screeningRepository = screeningRepository;
        this.formatPriceRepository = formatPriceRepository;
        this.seatTypeSurchargeRepository = seatTypeSurchargeRepository;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public TicketPrice getTicketPrice(Long screeningId, Long seatId) {
        var screening = screeningRepository.findById(screeningId)
                .orElseThrow(() -> screeningNotFound(screeningId));
        var seat = screeningRepository.findSeatOfScreening(screeningId, seatId)
                .orElseThrow(() -> new InvalidRequestException(
                        "Seat " + seatId + " is not part of the screen of screening " + screeningId));
        return new TicketPrice(basePriceOf(screening), surchargeOf(seat));
    }

    @Override
    @Transactional(readOnly = true)
    public ScreeningSeatMap getSeatMap(Long screeningId) {
        var screening = screeningRepository.findWithMovieScreenAndCinemaById(screeningId)
                .orElseThrow(() -> screeningNotFound(screeningId));
        var basePrice = basePriceOf(screening);
        var surcharges = seatTypeSurchargeRepository.findAll().stream()
                .collect(Collectors.toMap(SeatTypeSurcharge::getSeatType, SeatTypeSurcharge::getSurcharge));
        var seats = screening.getScreen().getSeats().stream()
                .sorted(Comparator.comparingInt(Seat::getRowNumber).thenComparingInt(Seat::getColumnNumber))
                .map(seat -> new ScreeningSeat(seat.getId(), seat.getRowNumber(), seat.getColumnNumber(),
                        seat.getSeatType().name(),
                        basePrice.add(surcharges.getOrDefault(seat.getSeatType(), BigDecimal.ZERO.setScale(2)))))
                .toList();
        var rows = seats.stream().mapToInt(ScreeningSeat::row).max().orElse(0);
        var columns = seats.stream().mapToInt(ScreeningSeat::column).max().orElse(0);
        return new ScreeningSeatMap(screeningId, rows, columns, seats);
    }

    @Override
    @Transactional(readOnly = true)
    public void checkScreeningIsOnSale(Long screeningId) {
        var screening = screeningRepository.findWithMovieScreenAndCinemaById(screeningId)
                .orElseThrow(() -> screeningNotFound(screeningId));
        if (!screening.getStartTime().isAfter(clock.instant())) {
            throw new InvalidRequestException("Screening " + screeningId + " has already started");
        }
        var screen = screening.getScreen();
        if (!screening.getMovie().isActive() || !screen.isActive() || !screen.getCinema().isActive()) {
            throw new InvalidRequestException("Screening " + screeningId + " is not on sale");
        }
    }

    private BigDecimal basePriceOf(Screening screening) {
        var cinema = screening.getScreen().getCinema();
        return formatPriceRepository.findByCinemaIdAndFormat(cinema.getId(), screening.getFormat())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cinema " + cinema.getName() + " has no price for format " + screening.getFormat()))
                .getPrice();
    }

    private BigDecimal surchargeOf(Seat seat) {
        return seatTypeSurchargeRepository.findBySeatType(seat.getSeatType())
                .map(SeatTypeSurcharge::getSurcharge)
                .orElse(BigDecimal.ZERO.setScale(2));
    }

    private static ResourceNotFoundException screeningNotFound(Long screeningId) {
        return new ResourceNotFoundException("Screening " + screeningId + " was not found");
    }
}
