package com.jacobo.cinekt.booking.interfaces;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jacobo.cinekt.booking.domain.model.queries.GetAllBookingsForAdministrationQuery;
import com.jacobo.cinekt.booking.domain.model.valueobjects.BookingStatus;
import com.jacobo.cinekt.booking.domain.services.BookingQueryService;
import com.jacobo.cinekt.booking.interfaces.rest.resources.BookingResource;
import com.jacobo.cinekt.booking.interfaces.rest.transform.BookingResourceFromEntityAssembler;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(value = "/api/v1/admin/bookings", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Bookings Administration", description = "Booking Administration Endpoints")
public class AdminBookingsController {

    private final BookingQueryService bookingQueryService;

    public AdminBookingsController(BookingQueryService bookingQueryService) {
        this.bookingQueryService = bookingQueryService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<BookingResource>> getAllBookings(@RequestParam(required = false) Long screeningId,
            @RequestParam(required = false) BookingStatus status) {
        var bookings = bookingQueryService.handle(new GetAllBookingsForAdministrationQuery(screeningId, status));
        return ResponseEntity.ok(bookings.stream()
                .map(BookingResourceFromEntityAssembler::toResourceFromEntity)
                .toList());
    }
}