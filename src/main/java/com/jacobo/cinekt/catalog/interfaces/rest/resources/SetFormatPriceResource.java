package com.jacobo.cinekt.catalog.interfaces.rest.resources;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;

public record SetFormatPriceResource(@NotNull BigDecimal price) {
}
