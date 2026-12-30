package com.jacobo.cinekt.catalog.domain.model.valueobjects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Cinema;
import com.jacobo.cinekt.catalog.domain.model.aggregates.FormatPrice;
import com.jacobo.cinekt.shared.domain.model.exceptions.InvalidRequestException;

class PriceAmountTest {

    @Test
    void aNegativeAmountIsRejected() {
        // Act
        var thrown = catchThrowable(() -> new PriceAmount(new BigDecimal("-5.00")));

        // Assert
        assertThat(thrown).isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void anAmountWithMoreThanTwoDecimalsIsRejected() {
        // Act
        var thrown = catchThrowable(() -> new PriceAmount(new BigDecimal("18.505")));

        // Assert
        assertThat(thrown).isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void aTicketPriceOfZeroIsRejectedEvenThoughAZeroSurchargeIsValid() {
        // Arrange
        var cinema = new Cinema(new CinemaDetails("Cinekt Centro", "Av. Principal 123", null));
        var zero = new PriceAmount(BigDecimal.ZERO);

        // Act
        var thrown = catchThrowable(() -> new FormatPrice(cinema, ScreeningFormat.TWO_D, zero));

        // Assert
        assertThat(thrown).isInstanceOf(InvalidRequestException.class);
    }
}
