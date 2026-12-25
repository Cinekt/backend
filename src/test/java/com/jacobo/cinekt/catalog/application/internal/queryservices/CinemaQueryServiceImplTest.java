package com.jacobo.cinekt.catalog.application.internal.queryservices;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jacobo.cinekt.catalog.domain.model.queries.GetAllCinemasForAdministrationQuery;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.CinemaRepository;

@ExtendWith(MockitoExtension.class)
class CinemaQueryServiceImplTest {

    @Mock
    private CinemaRepository cinemaRepository;

    private CinemaQueryServiceImpl cinemaQueryService;

    @BeforeEach
    void setUp() {
        cinemaQueryService = new CinemaQueryServiceImpl(cinemaRepository);
    }

    @Test
    void askingForInactiveCinemasReturnsOnlyDeactivatedOnes() {
        // Arrange
        when(cinemaRepository.findAllByActiveOrderByNameAsc(false)).thenReturn(List.of());

        // Act
        cinemaQueryService.handle(new GetAllCinemasForAdministrationQuery(false));

        // Assert
        verify(cinemaRepository).findAllByActiveOrderByNameAsc(false);
        verify(cinemaRepository, never()).findAllByOrderByNameAsc();
    }

    @Test
    void askingWithoutAnActiveFilterReturnsEveryCinema() {
        // Arrange
        when(cinemaRepository.findAllByOrderByNameAsc()).thenReturn(List.of());

        // Act
        cinemaQueryService.handle(new GetAllCinemasForAdministrationQuery(null));

        // Assert
        verify(cinemaRepository).findAllByOrderByNameAsc();
        verify(cinemaRepository, never()).findAllByActiveOrderByNameAsc(anyBoolean());
    }
}
