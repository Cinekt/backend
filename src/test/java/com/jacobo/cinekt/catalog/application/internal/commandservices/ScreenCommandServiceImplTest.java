package com.jacobo.cinekt.catalog.application.internal.commandservices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Cinema;
import com.jacobo.cinekt.catalog.domain.model.aggregates.Screen;
import com.jacobo.cinekt.catalog.domain.model.commands.CreateScreenCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.DeactivateScreenCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.ReplaceScreenLayoutCommand;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.CinemaDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreenDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatLayout;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatPlacement;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatType;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.CinemaRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.ScreenRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.ScreeningRepository;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceConflictException;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class ScreenCommandServiceImplTest {

    private static final Long CINEMA_ID = 1L;
    private static final Long OTHER_CINEMA_ID = 2L;
    private static final Long SCREEN_ID = 10L;

    @Mock
    private ScreenRepository screenRepository;

    @Mock
    private CinemaRepository cinemaRepository;

    @Mock
    private ScreeningRepository screeningRepository;

    private ScreenCommandServiceImpl screenCommandService;

    @BeforeEach
    void setUp() {
        screenCommandService = new ScreenCommandServiceImpl(screenRepository, cinemaRepository, screeningRepository);
    }

    @Test
    void theLayoutOfAScreenThatAlreadyHasScreeningsCannotBeReplaced() {
        // Arrange
        var screen = screenNamed("Sala 1");
        screen.applyLayout(layoutOf(new SeatPlacement(1, 1, SeatType.REGULAR)));
        when(screenRepository.findById(SCREEN_ID)).thenReturn(Optional.of(screen));
        when(screeningRepository.existsByScreenId(SCREEN_ID)).thenReturn(true);
        var newLayout = layoutOf(new SeatPlacement(1, 1, SeatType.VIP));

        // Act
        var thrown = catchThrowable(() -> screenCommandService.handle(new ReplaceScreenLayoutCommand(SCREEN_ID, newLayout)));

        // Assert
        assertThat(thrown).isInstanceOf(ResourceConflictException.class);
        assertThat(screen.getSeats().get(0).getSeatType()).isEqualTo(SeatType.REGULAR);
    }

    @Test
    void replacingTheLayoutSwapsEveryPreviousSeatForTheNewOnes() {
        // Arrange
        var screen = screenNamed("Sala 1");
        screen.applyLayout(layoutOf(new SeatPlacement(1, 1, SeatType.REGULAR), new SeatPlacement(1, 2, SeatType.REGULAR)));
        when(screenRepository.findById(SCREEN_ID)).thenReturn(Optional.of(screen));
        var newLayout = layoutOf(new SeatPlacement(1, 1, SeatType.VIP));

        // Act
        screenCommandService.handle(new ReplaceScreenLayoutCommand(SCREEN_ID, newLayout));

        // Assert
        assertThat(screen.getSeats()).hasSize(1);
        assertThat(screen.getSeats().get(0).getSeatType()).isEqualTo(SeatType.VIP);
    }

    @Test
    void creatingAScreenWithANameAlreadyUsedInThatCinemaIsRejected() {
        // Arrange
        when(cinemaRepository.findById(CINEMA_ID)).thenReturn(Optional.of(cinema()));
        when(screenRepository.existsByCinemaIdAndName(CINEMA_ID, "Sala 1")).thenReturn(true);

        // Act
        var thrown = catchThrowable(() -> screenCommandService.handle(
                new CreateScreenCommand(CINEMA_ID, new ScreenDetails("Sala 1"))));

        // Assert
        assertThat(thrown).isInstanceOf(ResourceConflictException.class);
        verify(screenRepository, never()).save(any());
    }

    @Test
    void theSameScreenNameIsAllowedInADifferentCinema() {
        // Arrange
        when(cinemaRepository.findById(OTHER_CINEMA_ID)).thenReturn(Optional.of(cinema()));
        when(screenRepository.existsByCinemaIdAndName(OTHER_CINEMA_ID, "Sala 1")).thenReturn(false);
        when(screenRepository.save(any(Screen.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        var screen = screenCommandService.handle(new CreateScreenCommand(OTHER_CINEMA_ID, new ScreenDetails("Sala 1")));

        // Assert
        assertThat(screen.getName()).isEqualTo("Sala 1");
    }

    @Test
    void creatingAScreenInACinemaThatDoesNotExistIsRejected() {
        // Arrange
        when(cinemaRepository.findById(CINEMA_ID)).thenReturn(Optional.empty());

        // Act
        var thrown = catchThrowable(() -> screenCommandService.handle(
                new CreateScreenCommand(CINEMA_ID, new ScreenDetails("Sala 1"))));

        // Assert
        assertThat(thrown).isInstanceOf(ResourceNotFoundException.class);
        verify(screenRepository, never()).save(any());
    }

    @Test
    void deletingAScreenMarksItInactiveInsteadOfRemovingTheRow() {
        // Arrange
        var screen = screenNamed("Sala 1");
        when(screenRepository.findById(SCREEN_ID)).thenReturn(Optional.of(screen));

        // Act
        screenCommandService.handle(new DeactivateScreenCommand(SCREEN_ID));

        // Assert
        assertThat(screen.isActive()).isFalse();
        verify(screenRepository).save(screen);
        verify(screenRepository, never()).delete(any());
        verify(screenRepository, never()).deleteById(any());
    }

    private Cinema cinema() {
        return new Cinema(new CinemaDetails("Cinekt Centro", "Av. Principal 123, Lima", null));
    }

    private Screen screenNamed(String name) {
        return new Screen(cinema(), new ScreenDetails(name));
    }

    private SeatLayout layoutOf(SeatPlacement... placements) {
        return new SeatLayout(List.of(placements));
    }
}
