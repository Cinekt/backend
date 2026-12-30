package com.jacobo.cinekt.catalog.interfaces.rest.resources;

import java.math.BigDecimal;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreeningFormat;

public record FormatPriceResource(Long id, Long cinemaId, ScreeningFormat format, BigDecimal price) {
}
