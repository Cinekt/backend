package com.jacobo.cinekt.catalog.interfaces;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jacobo.cinekt.catalog.domain.model.queries.GetScreeningsByMovieAndDateQuery;
import com.jacobo.cinekt.catalog.domain.services.ScreeningCommandService;
import com.jacobo.cinekt.catalog.domain.services.ScreeningQueryService;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.CreateScreeningResource;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.ScreeningResource;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.CreateScreeningCommandFromResourceAssembler;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.ScreeningResourceFromEntityAssembler;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/api/v1/screenings", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Screenings", description = "Screening Schedule Endpoints")
public class ScreeningsController {

    private final ScreeningCommandService screeningCommandService;
    private final ScreeningQueryService screeningQueryService;

    public ScreeningsController(ScreeningCommandService screeningCommandService,
            ScreeningQueryService screeningQueryService) {
        this.screeningCommandService = screeningCommandService;
        this.screeningQueryService = screeningQueryService;
    }

    @GetMapping
    public ResponseEntity<List<ScreeningResource>> getScreeningsOfMovieOnDate(@RequestParam Long movieId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        var screenings = screeningQueryService.handle(new GetScreeningsByMovieAndDateQuery(movieId, date));
        return ResponseEntity.ok(screenings.stream()
                .map(ScreeningResourceFromEntityAssembler::toResourceFromEntity)
                .toList());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ScreeningResource> createScreening(@Valid @RequestBody CreateScreeningResource resource) {
        var command = CreateScreeningCommandFromResourceAssembler.toCommandFromResource(resource);
        var screening = screeningCommandService.handle(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ScreeningResourceFromEntityAssembler.toResourceFromEntity(screening));
    }
}
