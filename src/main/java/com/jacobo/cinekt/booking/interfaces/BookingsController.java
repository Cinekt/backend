package com.jacobo.cinekt.booking.interfaces;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jacobo.cinekt.booking.domain.model.commands.ReleaseBookingCommand;
import com.jacobo.cinekt.booking.domain.model.queries.GetBookingsOfUserQuery;
import com.jacobo.cinekt.booking.domain.services.BookingCommandService;
import com.jacobo.cinekt.booking.domain.services.BookingQueryService;
import com.jacobo.cinekt.booking.interfaces.rest.resources.BookingResource;
import com.jacobo.cinekt.booking.interfaces.rest.resources.CreateBookingResource;
import com.jacobo.cinekt.booking.interfaces.rest.transform.BookingResourceFromEntityAssembler;
import com.jacobo.cinekt.booking.interfaces.rest.transform.CreateBookingCommandFromResourceAssembler;
import com.jacobo.cinekt.iam.interfaces.acl.IamContextFacade;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/api/v1/bookings", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Bookings", description = "Seat Booking Endpoints")
public class BookingsController {

    private final BookingCommandService bookingCommandService;
    private final BookingQueryService bookingQueryService;
    private final IamContextFacade iamContextFacade;

    public BookingsController(BookingCommandService bookingCommandService, BookingQueryService bookingQueryService,
            IamContextFacade iamContextFacade) {
        this.bookingCommandService = bookingCommandService;
        this.bookingQueryService = bookingQueryService;
        this.iamContextFacade = iamContextFacade;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<BookingResource> createBooking(@Valid @RequestBody CreateBookingResource resource) {
        var command = CreateBookingCommandFromResourceAssembler.toCommandFromResource(
                iamContextFacade.getCurrentUserId(), resource);
        var booking = bookingCommandService.handle(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BookingResourceFromEntityAssembler.toResourceFromEntity(booking));
    }

    @DeleteMapping("/{bookingId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> releaseBooking(@PathVariable Long bookingId) {
        bookingCommandService.handle(new ReleaseBookingCommand(iamContextFacade.getCurrentUserId(), bookingId));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mine")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<BookingResource>> getMyBookings() {
        var bookings = bookingQueryService.handle(new GetBookingsOfUserQuery(iamContextFacade.getCurrentUserId()));
        return ResponseEntity.ok(bookings.stream()
                .map(BookingResourceFromEntityAssembler::toResourceFromEntity)
                .toList());
    }
}