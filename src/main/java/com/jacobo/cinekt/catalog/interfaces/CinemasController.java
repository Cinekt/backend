package com.jacobo.cinekt.catalog.interfaces;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jacobo.cinekt.catalog.domain.model.commands.DeactivateCinemaCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.ReactivateCinemaCommand;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllCinemasQuery;
import com.jacobo.cinekt.catalog.domain.services.CinemaCommandService;
import com.jacobo.cinekt.catalog.domain.services.CinemaQueryService;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.CinemaDetailsResource;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.CinemaResource;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.CinemaResourceFromEntityAssembler;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.CreateCinemaCommandFromResourceAssembler;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.UpdateCinemaCommandFromResourceAssembler;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/api/v1/cinemas", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Cinemas", description = "Cinema Catalog Endpoints")
public class CinemasController {

    private final CinemaCommandService cinemaCommandService;
    private final CinemaQueryService cinemaQueryService;

    public CinemasController(CinemaCommandService cinemaCommandService, CinemaQueryService cinemaQueryService) {
        this.cinemaCommandService = cinemaCommandService;
        this.cinemaQueryService = cinemaQueryService;
    }

    @GetMapping
    public ResponseEntity<List<CinemaResource>> getAllCinemas() {
        var cinemas = cinemaQueryService.handle(new GetAllCinemasQuery());
        return ResponseEntity.ok(cinemas.stream()
                .map(CinemaResourceFromEntityAssembler::toResourceFromEntity)
                .toList());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CinemaResource> createCinema(@Valid @RequestBody CinemaDetailsResource resource) {
        var command = CreateCinemaCommandFromResourceAssembler.toCommandFromResource(resource);
        var cinema = cinemaCommandService.handle(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CinemaResourceFromEntityAssembler.toResourceFromEntity(cinema));
    }

    @PutMapping("/{cinemaId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CinemaResource> updateCinema(@PathVariable Long cinemaId,
            @Valid @RequestBody CinemaDetailsResource resource) {
        var command = UpdateCinemaCommandFromResourceAssembler.toCommandFromResource(cinemaId, resource);
        var cinema = cinemaCommandService.handle(command);
        return ResponseEntity.ok(CinemaResourceFromEntityAssembler.toResourceFromEntity(cinema));
    }

    @DeleteMapping("/{cinemaId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCinema(@PathVariable Long cinemaId) {
        cinemaCommandService.handle(new DeactivateCinemaCommand(cinemaId));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{cinemaId}/reactivation")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> reactivateCinema(@PathVariable Long cinemaId) {
        cinemaCommandService.handle(new ReactivateCinemaCommand(cinemaId));
        return ResponseEntity.noContent().build();
    }
}
