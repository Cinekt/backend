package com.jacobo.cinekt.booking.application.internal.queryservices;

import java.time.Clock;
import java.util.HashSet;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jacobo.cinekt.booking.application.internal.outboundservices.acl.ExternalCatalogService;
import com.jacobo.cinekt.booking.domain.model.aggregates.Booking;
import com.jacobo.cinekt.booking.domain.model.queries.GetAllBookingsForAdministrationQuery;
import com.jacobo.cinekt.booking.domain.model.queries.GetBookingsOfUserQuery;
import com.jacobo.cinekt.booking.domain.model.queries.GetSeatMapQuery;
import com.jacobo.cinekt.booking.domain.model.valueobjects.SeatMap;
import com.jacobo.cinekt.booking.domain.services.BookingQueryService;
import com.jacobo.cinekt.booking.infrastructure.persistence.jpa.repositories.BookingRepository;
import com.jacobo.cinekt.booking.infrastructure.persistence.jpa.repositories.BookingSeatRepository;

@Service
public class BookingQueryServiceImpl implements BookingQueryService {

    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final ExternalCatalogService externalCatalogService;
    private final Clock clock;

    public BookingQueryServiceImpl(BookingRepository bookingRepository, BookingSeatRepository bookingSeatRepository,
            ExternalCatalogService externalCatalogService, Clock clock) {
        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;
        this.externalCatalogService = externalCatalogService;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public SeatMap handle(GetSeatMapQuery query) {
        var occupied = new HashSet<>(bookingSeatRepository.findOccupiedSeatIds(query.screeningId(), clock.instant()));
        return externalCatalogService.fetchSeatMap(query.screeningId(), occupied);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Booking> handle(GetBookingsOfUserQuery query) {
        return bookingRepository.findAllByUserIdOrderByCreatedAtDesc(query.userId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Booking> handle(GetAllBookingsForAdministrationQuery query) {
        return bookingRepository.findAllForAdministration(query.screeningId(), query.status());
    }
}
