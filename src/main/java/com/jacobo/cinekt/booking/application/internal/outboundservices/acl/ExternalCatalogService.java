package com.jacobo.cinekt.booking.application.internal.outboundservices.acl;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.jacobo.cinekt.booking.domain.model.valueobjects.SeatAvailability;
import com.jacobo.cinekt.booking.domain.model.valueobjects.SeatHold;
import com.jacobo.cinekt.booking.domain.model.valueobjects.SeatMap;
import com.jacobo.cinekt.booking.domain.model.valueobjects.SeatMapSeat;
import com.jacobo.cinekt.catalog.interfaces.acl.CatalogQueryFacade;
import com.jacobo.cinekt.catalog.interfaces.acl.ScreeningSeat;

@Service
public class ExternalCatalogService {

    private final CatalogQueryFacade catalogQueryFacade;

    public ExternalCatalogService(CatalogQueryFacade catalogQueryFacade) {
        this.catalogQueryFacade = catalogQueryFacade;
    }

    public void checkScreeningIsOnSale(Long screeningId) {
        catalogQueryFacade.checkScreeningIsOnSale(screeningId);
    }

    public List<SeatHold> priceSeats(Long screeningId, List<Long> seatIds) {
        return seatIds.stream()
                .map(seatId -> new SeatHold(seatId, catalogQueryFacade.getTicketPrice(screeningId, seatId).total()))
                .toList();
    }

    public SeatMap fetchSeatMap(Long screeningId, Set<Long> occupiedSeatIds) {
        var layout = catalogQueryFacade.getSeatMap(screeningId);
        var seats = layout.seats().stream()
                .map(seat -> toSeatMapSeat(seat, occupiedSeatIds))
                .toList();
        return new SeatMap(layout.screeningId(), layout.rows(), layout.columns(), seats);
    }

    private static SeatMapSeat toSeatMapSeat(ScreeningSeat seat, Set<Long> occupiedSeatIds) {
        var status = occupiedSeatIds.contains(seat.seatId()) ? SeatAvailability.OCCUPIED : SeatAvailability.AVAILABLE;
        return new SeatMapSeat(seat.seatId(), seat.row(), seat.column(), seat.seatType(), seat.price(), status);
    }
}
