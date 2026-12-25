package com.jacobo.cinekt.catalog.application.internal.commandservices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Cinema;
import com.jacobo.cinekt.catalog.domain.model.commands.CreateCinemaCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.DeactivateCinemaCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.ReactivateCinemaCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.UpdateCinemaCommand;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.CinemaDetails;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.CinemaRepository;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceConflictException;

@ExtendWith(MockitoExtension.class)
class CinemaCommandServiceImplTest {

    private static final Long CINEMA_ID = 1L;

    @Mock
    private CinemaRepository cinemaRepository;

    private CinemaCommandServiceImpl cinemaCommandService;

    @BeforeEach
    void setUp() {
        cinemaCommandService = new CinemaCommandServiceImpl(cinemaRepository);
    }

    @Test
    void deletingACinemaMarksItInactiveInsteadOfRemovingTheRow() {
        // Arrange
        var cinema = cinemaNamed("Cinekt Centro");
        when(cinemaRepository.findById(CINEMA_ID)).thenReturn(Optional.of(cinema));

        // Act
        cinemaCommandService.handle(new DeactivateCinemaCommand(CINEMA_ID));

        // Assert
        assertThat(cinema.isActive()).isFalse();
        verify(cinemaRepository).save(cinema);
        verify(cinemaRepository, never()).delete(any());
        verify(cinemaRepository, never()).deleteById(any());
    }

    @Test
    void aDeactivatedCinemaCanStillBeEditedWithoutComingBackToTheListing() {
        // Arrange
        var cinema = cinemaNamed("Cinekt Centro");
        cinema.deactivate();
        when(cinemaRepository.findById(CINEMA_ID)).thenReturn(Optional.of(cinema));
        when(cinemaRepository.existsByNameAndIdNot("Cinekt Centro Renovado", CINEMA_ID)).thenReturn(false);

        // Act
        cinemaCommandService.handle(new UpdateCinemaCommand(CINEMA_ID, detailsOf("Cinekt Centro Renovado")));

        // Assert
        assertThat(cinema.getName()).isEqualTo("Cinekt Centro Renovado");
        assertThat(cinema.isActive()).isFalse();
    }

    @Test
    void reactivatingADeactivatedCinemaPutsItBackInTheListing() {
        // Arrange
        var cinema = cinemaNamed("Cinekt Centro");
        cinema.deactivate();
        when(cinemaRepository.findById(CINEMA_ID)).thenReturn(Optional.of(cinema));

        // Act
        cinemaCommandService.handle(new ReactivateCinemaCommand(CINEMA_ID));

        // Assert
        assertThat(cinema.isActive()).isTrue();
        verify(cinemaRepository).save(cinema);
    }

    @Test
    void creatingACinemaWithANameAlreadyInUseIsRejected() {
        // Arrange
        when(cinemaRepository.existsByName("Cinekt Centro")).thenReturn(true);

        // Act
        var thrown = catchThrowable(
                () -> cinemaCommandService.handle(new CreateCinemaCommand(detailsOf("Cinekt Centro"))));

        // Assert
        assertThat(thrown).isInstanceOf(ResourceConflictException.class);
        verify(cinemaRepository, never()).save(any());
    }

    @Test
    void renamingACinemaToTheNameOfAnotherCinemaIsRejected() {
        // Arrange
        var cinema = cinemaNamed("Cinekt Centro");
        when(cinemaRepository.findById(CINEMA_ID)).thenReturn(Optional.of(cinema));
        when(cinemaRepository.existsByNameAndIdNot("Cinekt Norte", CINEMA_ID)).thenReturn(true);

        // Act
        var thrown = catchThrowable(
                () -> cinemaCommandService.handle(new UpdateCinemaCommand(CINEMA_ID, detailsOf("Cinekt Norte"))));

        // Assert
        assertThat(thrown).isInstanceOf(ResourceConflictException.class);
        assertThat(cinema.getName()).isEqualTo("Cinekt Centro");
        verify(cinemaRepository, never()).save(any());
    }

    @Test
    void editingACinemaWithoutChangingItsNameIsAllowed() {
        // Arrange
        var cinema = cinemaNamed("Cinekt Centro");
        when(cinemaRepository.findById(CINEMA_ID)).thenReturn(Optional.of(cinema));
        when(cinemaRepository.existsByNameAndIdNot("Cinekt Centro", CINEMA_ID)).thenReturn(false);
        var newDetails = new CinemaDetails("Cinekt Centro", "Av. Nueva 456, Lima", "cinemas/centro.jpg");

        // Act
        cinemaCommandService.handle(new UpdateCinemaCommand(CINEMA_ID, newDetails));

        // Assert
        assertThat(cinema.getAddress()).isEqualTo("Av. Nueva 456, Lima");
        verify(cinemaRepository).save(cinema);
    }

    private Cinema cinemaNamed(String name) {
        return new Cinema(detailsOf(name));
    }

    private CinemaDetails detailsOf(String name) {
        return new CinemaDetails(name, "Av. Principal 123, Lima", "cinemas/centro.jpg");
    }
}
