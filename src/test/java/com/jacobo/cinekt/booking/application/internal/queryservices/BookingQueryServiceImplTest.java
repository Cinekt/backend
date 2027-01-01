package com.jacobo.cinekt.booking.application.internal.queryservices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jacobo.cinekt.booking.application.internal.outboundservices.acl.ExternalCatalogService;
import com.jacobo.cinekt.booking.domain.model.queries.GetSeatMapQuery;
import com.jacobo.cinekt.booking.domain.model.valueobjects.SeatMap;
import com.jacobo.cinekt.booking.infrastructure.persistence.jpa.repositories.BookingRepository;
import com.jacobo.cinekt.booking.infrastructure.persistence.jpa.repositories.BookingSeatRepository;

@ExtendWith(MockitoExtension.class)
class BookingQueryServiceImplTest {

    private static final Long SCREENING_ID = 88L;
    private static final Instant NOW = Instant.parse("2027-01-11T20:00:00Z");

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private BookingSeatRepository bookingSeatRepository;

    @Mock
    private ExternalCatalogService externalCatalogService;

    @Test
    void theSeatMapIsBuiltWithTheSeatsThatAreTakenRightNow() {
        // Arrange: seat 502 is taken at this moment
        var service = new BookingQueryServiceImpl(bookingRepository, bookingSeatRepository, externalCatalogService,
                Clock.fixed(NOW, ZoneOffset.UTC));
        when(bookingSeatRepository.findOccupiedSeatIds(SCREENING_ID, NOW)).thenReturn(List.of(502L));
        var expected = new SeatMap(SCREENING_ID, 1, 2, List.of());
        when(externalCatalogService.fetchSeatMap(SCREENING_ID, Set.of(502L))).thenReturn(expected);

        // Act
        var seatMap = service.handle(new GetSeatMapQuery(SCREENING_ID));

        // Assert
        assertThat(seatMap).isEqualTo(expected);
    }
}
