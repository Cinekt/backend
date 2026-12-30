package com.jacobo.cinekt.catalog.domain.model.commands;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.PriceAmount;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreeningFormat;

public record SetFormatPriceCommand(Long cinemaId, ScreeningFormat format, PriceAmount price) {
}
