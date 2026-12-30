package com.jacobo.cinekt.catalog.application.internal.commandservices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Cinema;
import com.jacobo.cinekt.catalog.domain.model.aggregates.FormatPrice;
import com.jacobo.cinekt.catalog.domain.model.commands.SetFormatPriceCommand;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.CinemaDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.PriceAmount;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreeningFormat;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.CinemaRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.FormatPriceRepository;

@ExtendWith(MockitoExtension.class)
class FormatPriceCommandServiceImplTest {

    private static final Long CINEMA_ID = 1L;

    @Mock
    private FormatPriceRepository formatPriceRepository;

    @Mock
    private CinemaRepository cinemaRepository;

    private FormatPriceCommandServiceImpl formatPriceCommandService;

    @BeforeEach
    void setUp() {
        formatPriceCommandService = new FormatPriceCommandServiceImpl(formatPriceRepository, cinemaRepository);
    }

    @Test
    void settingThePriceOfAFormatThatAlreadyHasOneChangesItInsteadOfAddingASecond() {
        // Arrange: 3D already costs S/ 20 in this cinema
        var cinema = new Cinema(new CinemaDetails("Cinekt Centro", "Av. Principal 123", null));
        var existing = new FormatPrice(cinema, ScreeningFormat.THREE_D, new PriceAmount(new BigDecimal("20.00")));
        when(cinemaRepository.findById(CINEMA_ID)).thenReturn(Optional.of(cinema));
        when(formatPriceRepository.findByCinemaIdAndFormat(CINEMA_ID, ScreeningFormat.THREE_D))
                .thenReturn(Optional.of(existing));
        when(formatPriceRepository.save(any(FormatPrice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        var result = formatPriceCommandService.handle(new SetFormatPriceCommand(
                CINEMA_ID, ScreeningFormat.THREE_D, new PriceAmount(new BigDecimal("22.00"))));

        // Assert
        assertThat(result).isSameAs(existing);
        assertThat(result.getPrice()).isEqualByComparingTo("22.00");
        verify(formatPriceRepository).save(existing);
    }
}
