package com.jacobo.cinekt.catalog.interfaces;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jacobo.cinekt.catalog.domain.model.commands.SetFormatPriceCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.SetSeatTypeSurchargeCommand;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.PriceAmount;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreeningFormat;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatType;
import com.jacobo.cinekt.catalog.domain.services.FormatPriceCommandService;
import com.jacobo.cinekt.catalog.domain.services.SeatTypeSurchargeCommandService;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.FormatPriceResource;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.SeatTypeSurchargeResource;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.SetFormatPriceResource;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.SetSeatTypeSurchargeResource;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.FormatPriceResourceFromEntityAssembler;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.SeatTypeSurchargeResourceFromEntityAssembler;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/api/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Pricing", description = "Ticket Price Endpoints")
public class PricingController {

    private final FormatPriceCommandService formatPriceCommandService;
    private final SeatTypeSurchargeCommandService seatTypeSurchargeCommandService;

    public PricingController(FormatPriceCommandService formatPriceCommandService,
            SeatTypeSurchargeCommandService seatTypeSurchargeCommandService) {
        this.formatPriceCommandService = formatPriceCommandService;
        this.seatTypeSurchargeCommandService = seatTypeSurchargeCommandService;
    }

    @PutMapping("/cinemas/{cinemaId}/format-prices/{format}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FormatPriceResource> setFormatPrice(@PathVariable Long cinemaId,
            @PathVariable ScreeningFormat format, @Valid @RequestBody SetFormatPriceResource resource) {
        var command = new SetFormatPriceCommand(cinemaId, format, new PriceAmount(resource.price()));
        var formatPrice = formatPriceCommandService.handle(command);
        return ResponseEntity.ok(FormatPriceResourceFromEntityAssembler.toResourceFromEntity(formatPrice));
    }

    @PutMapping("/seat-type-surcharges/{seatType}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SeatTypeSurchargeResource> setSeatTypeSurcharge(@PathVariable SeatType seatType,
            @Valid @RequestBody SetSeatTypeSurchargeResource resource) {
        var command = new SetSeatTypeSurchargeCommand(seatType, new PriceAmount(resource.surcharge()));
        var surcharge = seatTypeSurchargeCommandService.handle(command);
        return ResponseEntity.ok(SeatTypeSurchargeResourceFromEntityAssembler.toResourceFromEntity(surcharge));
    }
}
