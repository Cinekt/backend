package com.jacobo.cinekt.catalog.interfaces;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jacobo.cinekt.catalog.domain.model.commands.DeactivateScreenCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.ReactivateScreenCommand;
import com.jacobo.cinekt.catalog.domain.services.ScreenCommandService;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.ScreenDetailsResource;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.ScreenLayoutResource;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.ScreenResource;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.ScreenWithLayoutResource;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.CreateScreenCommandFromResourceAssembler;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.ReplaceScreenLayoutCommandFromResourceAssembler;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.ScreenResourceFromEntityAssembler;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.ScreenWithLayoutResourceFromEntityAssembler;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.UpdateScreenCommandFromResourceAssembler;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/api/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Screens", description = "Screen and Seat Layout Endpoints")
public class ScreensController {

    private final ScreenCommandService screenCommandService;

    public ScreensController(ScreenCommandService screenCommandService) {
        this.screenCommandService = screenCommandService;
    }

    @PostMapping("/cinemas/{cinemaId}/screens")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ScreenResource> createScreen(@PathVariable Long cinemaId,
            @Valid @RequestBody ScreenDetailsResource resource) {
        var command = CreateScreenCommandFromResourceAssembler.toCommandFromResource(cinemaId, resource);
        var screen = screenCommandService.handle(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ScreenResourceFromEntityAssembler.toResourceFromEntity(screen));
    }

    @PutMapping("/screens/{screenId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ScreenResource> updateScreen(@PathVariable Long screenId,
            @Valid @RequestBody ScreenDetailsResource resource) {
        var command = UpdateScreenCommandFromResourceAssembler.toCommandFromResource(screenId, resource);
        var screen = screenCommandService.handle(command);
        return ResponseEntity.ok(ScreenResourceFromEntityAssembler.toResourceFromEntity(screen));
    }

    @DeleteMapping("/screens/{screenId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteScreen(@PathVariable Long screenId) {
        screenCommandService.handle(new DeactivateScreenCommand(screenId));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/screens/{screenId}/reactivation")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> reactivateScreen(@PathVariable Long screenId) {
        screenCommandService.handle(new ReactivateScreenCommand(screenId));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/screens/{screenId}/layout")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ScreenWithLayoutResource> replaceLayout(@PathVariable Long screenId,
            @Valid @RequestBody ScreenLayoutResource resource) {
        var command = ReplaceScreenLayoutCommandFromResourceAssembler.toCommandFromResource(screenId, resource);
        var screen = screenCommandService.handle(command);
        return ResponseEntity.ok(ScreenWithLayoutResourceFromEntityAssembler.toResourceFromEntity(screen));
    }
}
