package com.jacobo.cinekt.catalog.interfaces.acl;

public interface CatalogQueryFacade {

    TicketPrice getTicketPrice(Long screeningId, Long seatId);
}
