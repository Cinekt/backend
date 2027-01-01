package com.jacobo.cinekt.catalog.application.acl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Cinema;
import com.jacobo.cinekt.catalog.domain.model.aggregates.FormatPrice;
import com.jacobo.cinekt.catalog.domain.model.aggregates.Movie;
import com.jacobo.cinekt.catalog.domain.model.aggregates.Screen;
import com.jacobo.cinekt.catalog.domain.model.aggregates.Screening;
import com.jacobo.cinekt.catalog.domain.model.aggregates.SeatTypeSurcharge;
import com.jacobo.cinekt.catalog.domain.model.entities.Seat;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.CinemaDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.MovieDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.PriceAmount;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreenDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreeningFormat;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatPlacement;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatType;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.Slug;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.FormatPriceRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.ScreeningRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.SeatTypeSurchargeRepository;
import com.jacobo.cinekt.shared.domain.model.exceptions.InvalidRequestException;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class CatalogQueryFacadeImplTest {

    private static final Long SCREENING_ID = 88L;
    private static final Long SEAT_ID = 501L;

    @Mock
    private ScreeningRepository screeningRepository;

    @Mock
    private FormatPriceRepository formatPriceRepository;

    @Mock
    private SeatTypeSurchargeRepository seatTypeSurchargeRepository;

    private CatalogQueryFacadeImpl catalogQueryFacade;

    private Cinema cinema;
    private Screen screen;

    @BeforeEach
    void setUp() {
        catalogQueryFacade = new CatalogQueryFacadeImpl(screeningRepository, formatPriceRepository,
                seatTypeSurchargeRepository, Clock.fixed(Instant.parse("2027-01-11T19:00:00Z"), ZoneOffset.UTC));
        cinema = new Cinema(new CinemaDetails("Cinekt Centro", "Av. Principal 123", null));
        screen = new Screen(cinema, new ScreenDetails("Sala 1"));
    }

    @Test
    void aVipSeatCostsTheFormatPriceOfTheCinemaPlusTheVipSurcharge() {
        // Arrange: 2D costs S/ 18 in this cinema and VIP adds S/ 10
        givenATwoDScreeningAndASeatOfType(SeatType.VIP);
        givenTheCinemaChargesForTwoD("18.00");
        when(seatTypeSurchargeRepository.findBySeatType(SeatType.VIP))
                .thenReturn(Optional.of(new SeatTypeSurcharge(SeatType.VIP, amount("10.00"))));

        // Act
        var price = catalogQueryFacade.getTicketPrice(SCREENING_ID, SEAT_ID);

        // Assert
        assertThat(price.basePrice()).isEqualByComparingTo("18.00");
        assertThat(price.surcharge()).isEqualByComparingTo("10.00");
        assertThat(price.total()).isEqualByComparingTo("28.00");
    }

    @Test
    void aSeatTypeWithoutADefinedSurchargeAddsNothing() {
        // Arrange
        givenATwoDScreeningAndASeatOfType(SeatType.REGULAR);
        givenTheCinemaChargesForTwoD("18.00");
        when(seatTypeSurchargeRepository.findBySeatType(SeatType.REGULAR)).thenReturn(Optional.empty());

        // Act
        var price = catalogQueryFacade.getTicketPrice(SCREENING_ID, SEAT_ID);

        // Assert
        assertThat(price.total()).isEqualByComparingTo("18.00");
    }

    @Test
    void aSeatThatIsNotInTheScreenOfTheScreeningIsRejected() {
        // Arrange
        when(screeningRepository.findById(SCREENING_ID)).thenReturn(Optional.of(twoDScreening()));
        when(screeningRepository.findSeatOfScreening(SCREENING_ID, SEAT_ID)).thenReturn(Optional.empty());

        // Act
        var thrown = catchThrowable(() -> catalogQueryFacade.getTicketPrice(SCREENING_ID, SEAT_ID));

        // Assert
        assertThat(thrown).isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void aFormatWithoutAPriceInThatCinemaCannotBePriced() {
        // Arrange
        givenATwoDScreeningAndASeatOfType(SeatType.REGULAR);
        when(formatPriceRepository.findByCinemaIdAndFormat(any(), eq(ScreeningFormat.TWO_D))).thenReturn(Optional.empty());

        // Act
        var thrown = catchThrowable(() -> catalogQueryFacade.getTicketPrice(SCREENING_ID, SEAT_ID));

        // Assert
        assertThat(thrown).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void aScreeningThatHasAlreadyStartedIsNotOnSale() {
        // Arrange: the clock says 19:00 and the screening started at 18:30
        var details = new MovieDetails("Dune", "Synopsis", 120, "PG-13", "Sci-Fi", null, "Director", "Cast",
                LocalDate.of(2026, 1, 1), false, false);
        var startedScreening = new Screening(new Movie(details, Slug.from("Dune")), screen,
                Instant.parse("2027-01-11T18:30:00Z"), ScreeningFormat.TWO_D);
        when(screeningRepository.findWithMovieScreenAndCinemaById(SCREENING_ID))
                .thenReturn(Optional.of(startedScreening));

        // Act
        var thrown = catchThrowable(() -> catalogQueryFacade.checkScreeningIsOnSale(SCREENING_ID));

        // Assert
        assertThat(thrown).isInstanceOf(InvalidRequestException.class);
    }

    private void givenATwoDScreeningAndASeatOfType(SeatType seatType) {
        when(screeningRepository.findById(SCREENING_ID)).thenReturn(Optional.of(twoDScreening()));
        when(screeningRepository.findSeatOfScreening(SCREENING_ID, SEAT_ID))
                .thenReturn(Optional.of(new Seat(screen, new SeatPlacement(1, 1, seatType))));
    }

    private void givenTheCinemaChargesForTwoD(String price) {
        when(formatPriceRepository.findByCinemaIdAndFormat(any(), eq(ScreeningFormat.TWO_D)))
                .thenReturn(Optional.of(new FormatPrice(cinema, ScreeningFormat.TWO_D, amount(price))));
    }

    private Screening twoDScreening() {
        var details = new MovieDetails("Dune", "Synopsis", 120, "PG-13", "Sci-Fi", null, "Director", "Cast",
                LocalDate.of(2026, 1, 1), false, false);
        var movie = new Movie(details, Slug.from("Dune"));
        return new Screening(movie, screen, Instant.parse("2027-01-11T20:00:00Z"), ScreeningFormat.TWO_D);
    }

    private static PriceAmount amount(String value) {
        return new PriceAmount(new BigDecimal(value));
    }
}
