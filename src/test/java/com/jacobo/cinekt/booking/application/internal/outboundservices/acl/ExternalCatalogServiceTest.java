package com.jacobo.cinekt.booking.application.internal.outboundservices.acl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jacobo.cinekt.booking.domain.model.valueobjects.SeatAvailability;
import com.jacobo.cinekt.catalog.interfaces.acl.CatalogQueryFacade;
import com.jacobo.cinekt.catalog.interfaces.acl.ScreeningSeat;
import com.jacobo.cinekt.catalog.interfaces.acl.ScreeningSeatMap;
import com.jacobo.cinekt.catalog.interfaces.acl.TicketPrice;

@ExtendWith(MockitoExtension.class)
class ExternalCatalogServiceTest {

    private static final Long SCREENING_ID = 88L;
    private static final Long SEAT_ID = 501L;

    @Mock
    private CatalogQueryFacade catalogQueryFacade;

    private ExternalCatalogService externalCatalogService;

    @BeforeEach
    void setUp() {
        externalCatalogService = new ExternalCatalogService(catalogQueryFacade);
    }

    @Test
    void shouldPriceEachSeatWithTheTotalCalculatedByTheCatalog() {
        // Arrange: 2D S/ 18 + VIP S/ 10
        when(catalogQueryFacade.getTicketPrice(SCREENING_ID, SEAT_ID))
                .thenReturn(new TicketPrice(new BigDecimal("18.00"), new BigDecimal("10.00")));

        // Act
        var holds = externalCatalogService.priceSeats(SCREENING_ID, List.of(SEAT_ID));

        // Assert
        assertThat(holds).hasSize(1);
        assertThat(holds.get(0).seatId()).isEqualTo(SEAT_ID);
        assertThat(holds.get(0).price()).isEqualByComparingTo("28.00");
    }

    @Test
    void theSeatMapMarksTheTakenSeatsAsOccupiedAndTheRestAsAvailable() {
        // Arrange: a row of two seats where seat 502 is taken
        when(catalogQueryFacade.getSeatMap(SCREENING_ID)).thenReturn(new ScreeningSeatMap(SCREENING_ID, 1, 2, List.of(
                new ScreeningSeat(501L, 1, 1, "REGULAR", new BigDecimal("18.00")),
                new ScreeningSeat(502L, 1, 2, "VIP", new BigDecimal("28.00")))));

        // Act
        var seatMap = externalCatalogService.fetchSeatMap(SCREENING_ID, Set.of(502L));

        // Assert
        assertThat(seatMap.seats().get(0).status()).isEqualTo(SeatAvailability.AVAILABLE);
        assertThat(seatMap.seats().get(1).status()).isEqualTo(SeatAvailability.OCCUPIED);
        assertThat(seatMap.seats().get(1).price()).isEqualByComparingTo("28.00");
    }
}
