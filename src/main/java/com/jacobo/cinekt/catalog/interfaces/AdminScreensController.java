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

import com.jacobo.cinekt.catalog.domain.model.queries.GetAllScreensByCinemaForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetScreenByIdForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.services.ScreenQueryService;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.ScreenResource;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.ScreenWithLayoutResource;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.ScreenResourceFromEntityAssembler;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.ScreenWithLayoutResourceFromEntityAssembler;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceNotFoundException;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(value = "/api/v1/admin", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Screens Administration", description = "Screen and Seat Layout Administration Endpoints")
public class AdminScreensController {

    private final ScreenQueryService screenQueryService;

    public AdminScreensController(ScreenQueryService screenQueryService) {
        this.screenQueryService = screenQueryService;
    }

    @GetMapping("/cinemas/{cinemaId}/screens")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ScreenResource>> getScreensOfCinema(@PathVariable Long cinemaId,
            @RequestParam(required = false) Boolean active) {
        var screens = screenQueryService.handle(new GetAllScreensByCinemaForAdministrationQuery(cinemaId, active));
        return ResponseEntity.ok(screens.stream()
                .map(ScreenResourceFromEntityAssembler::toResourceFromEntity)
                .toList());
    }

    @GetMapping("/screens/{screenId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ScreenWithLayoutResource> getScreenById(@PathVariable Long screenId) {
        var screen = screenQueryService.handle(new GetScreenByIdForAdministrationQuery(screenId))
                .orElseThrow(() -> new ResourceNotFoundException("Screen " + screenId + " was not found"));
        return ResponseEntity.ok(ScreenWithLayoutResourceFromEntityAssembler.toResourceFromEntity(screen));
    }
}
