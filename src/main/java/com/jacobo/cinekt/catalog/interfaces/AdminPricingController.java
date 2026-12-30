package com.jacobo.cinekt.catalog.interfaces;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jacobo.cinekt.catalog.domain.model.queries.GetAllSeatTypeSurchargesQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetFormatPricesByCinemaQuery;
import com.jacobo.cinekt.catalog.domain.services.FormatPriceQueryService;
import com.jacobo.cinekt.catalog.domain.services.SeatTypeSurchargeQueryService;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.FormatPriceResource;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.SeatTypeSurchargeResource;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.FormatPriceResourceFromEntityAssembler;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.SeatTypeSurchargeResourceFromEntityAssembler;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(value = "/api/v1/admin", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Pricing Administration", description = "Ticket Price Administration Endpoints")
public class AdminPricingController {

    private final FormatPriceQueryService formatPriceQueryService;
    private final SeatTypeSurchargeQueryService seatTypeSurchargeQueryService;

    public AdminPricingController(FormatPriceQueryService formatPriceQueryService,
            SeatTypeSurchargeQueryService seatTypeSurchargeQueryService) {
        this.formatPriceQueryService = formatPriceQueryService;
        this.seatTypeSurchargeQueryService = seatTypeSurchargeQueryService;
    }

    @GetMapping("/cinemas/{cinemaId}/format-prices")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<FormatPriceResource>> getFormatPricesOfCinema(@PathVariable Long cinemaId) {
        var prices = formatPriceQueryService.handle(new GetFormatPricesByCinemaQuery(cinemaId));
        return ResponseEntity.ok(prices.stream()
                .map(FormatPriceResourceFromEntityAssembler::toResourceFromEntity)
                .toList());
    }

    @GetMapping("/seat-type-surcharges")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SeatTypeSurchargeResource>> getSeatTypeSurcharges() {
        var surcharges = seatTypeSurchargeQueryService.handle(new GetAllSeatTypeSurchargesQuery());
        return ResponseEntity.ok(surcharges.stream()
                .map(SeatTypeSurchargeResourceFromEntityAssembler::toResourceFromEntity)
                .toList());
    }
}
