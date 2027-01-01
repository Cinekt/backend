package com.jacobo.cinekt.booking.interfaces;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jacobo.cinekt.booking.domain.model.queries.GetSeatMapQuery;
import com.jacobo.cinekt.booking.domain.services.BookingQueryService;
import com.jacobo.cinekt.booking.interfaces.rest.resources.SeatMapResource;
import com.jacobo.cinekt.booking.interfaces.rest.transform.SeatMapResourceFromValueObjectAssembler;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(value = "/api/v1/screenings", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Seat Map", description = "Seat Availability Endpoints")
public class SeatMapController {

    private final BookingQueryService bookingQueryService;

    public SeatMapController(BookingQueryService bookingQueryService) {
        this.bookingQueryService = bookingQueryService;
    }

    @GetMapping("/{screeningId}/seats")
    public ResponseEntity<SeatMapResource> getSeatMap(@PathVariable Long screeningId) {
        var seatMap = bookingQueryService.handle(new GetSeatMapQuery(screeningId));
        return ResponseEntity.ok(SeatMapResourceFromValueObjectAssembler.toResourceFromValueObject(seatMap));
    }
}