package com.jacobo.cinekt.catalog.domain.services;

import com.jacobo.cinekt.catalog.domain.model.aggregates.FormatPrice;
import com.jacobo.cinekt.catalog.domain.model.commands.SetFormatPriceCommand;

public interface FormatPriceCommandService {

    FormatPrice handle(SetFormatPriceCommand command);
}
