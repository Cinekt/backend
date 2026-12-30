package com.jacobo.cinekt.catalog.interfaces.rest.transform;

import com.jacobo.cinekt.catalog.domain.model.aggregates.FormatPrice;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.FormatPriceResource;

public class FormatPriceResourceFromEntityAssembler {

    public static FormatPriceResource toResourceFromEntity(FormatPrice formatPrice) {
        return new FormatPriceResource(
                formatPrice.getId(),
                formatPrice.getCinema().getId(),
                formatPrice.getFormat(),
                formatPrice.getPrice());
    }
}
