package com.jacobo.cinekt.catalog.application.acl;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jacobo.cinekt.catalog.domain.model.aggregates.SeatTypeSurcharge;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.FormatPriceRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.ScreeningRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.SeatTypeSurchargeRepository;
import com.jacobo.cinekt.catalog.interfaces.acl.CatalogQueryFacade;
import com.jacobo.cinekt.catalog.interfaces.acl.TicketPrice;
import com.jacobo.cinekt.shared.domain.model.exceptions.InvalidRequestException;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceNotFoundException;

@Service
public class CatalogQueryFacadeImpl implements CatalogQueryFacade {

    private final ScreeningRepository screeningRepository;
    private final FormatPriceRepository formatPriceRepository;
    private final SeatTypeSurchargeRepository seatTypeSurchargeRepository;

    public CatalogQueryFacadeImpl(ScreeningRepository screeningRepository,
            FormatPriceRepository formatPriceRepository, SeatTypeSurchargeRepository seatTypeSurchargeRepository) {
        this.screeningRepository = screeningRepository;
        this.formatPriceRepository = formatPriceRepository;
        this.seatTypeSurchargeRepository = seatTypeSurchargeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public TicketPrice getTicketPrice(Long screeningId, Long seatId) {
        var screening = screeningRepository.findById(screeningId)
                .orElseThrow(() -> new ResourceNotFoundException("Screening " + screeningId + " was not found"));
        var seat = screeningRepository.findSeatOfScreening(screeningId, seatId)
                .orElseThrow(() -> new InvalidRequestException(
                        "Seat " + seatId + " is not part of the screen of screening " + screeningId));
        var cinema = screening.getScreen().getCinema();
        var basePrice = formatPriceRepository.findByCinemaIdAndFormat(cinema.getId(), screening.getFormat())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cinema " + cinema.getName() + " has no price for format " + screening.getFormat()))
                .getPrice();
        var surcharge = seatTypeSurchargeRepository.findBySeatType(seat.getSeatType())
                .map(SeatTypeSurcharge::getSurcharge)
                .orElse(BigDecimal.ZERO.setScale(2));
        return new TicketPrice(basePrice, surcharge);
    }
}
