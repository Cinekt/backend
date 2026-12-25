package com.jacobo.cinekt.catalog.interfaces;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jacobo.cinekt.catalog.domain.model.queries.GetAllCinemasForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetCinemaByIdForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.services.CinemaQueryService;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.CinemaAdministrationResource;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.CinemaAdministrationResourceFromEntityAssembler;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceNotFoundException;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(value = "/api/v1/admin/cinemas", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Cinemas Administration", description = "Cinema Catalog Administration Endpoints")
public class AdminCinemasController {

    private final CinemaQueryService cinemaQueryService;

    public AdminCinemasController(CinemaQueryService cinemaQueryService) {
        this.cinemaQueryService = cinemaQueryService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CinemaAdministrationResource>> getAllCinemas(
            @RequestParam(required = false) Boolean active) {
        var cinemas = cinemaQueryService.handle(new GetAllCinemasForAdministrationQuery(active));
        return ResponseEntity.ok(cinemas.stream()
                .map(CinemaAdministrationResourceFromEntityAssembler::toResourceFromEntity)
                .toList());
    }

    @GetMapping("/{cinemaId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CinemaAdministrationResource> getCinemaById(@PathVariable Long cinemaId) {
        var cinema = cinemaQueryService.handle(new GetCinemaByIdForAdministrationQuery(cinemaId))
                .orElseThrow(() -> new ResourceNotFoundException("Cinema " + cinemaId + " was not found"));
        return ResponseEntity.ok(CinemaAdministrationResourceFromEntityAssembler.toResourceFromEntity(cinema));
    }
}
