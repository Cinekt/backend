package com.jacobo.cinekt.catalog.interfaces.acl;

import java.math.BigDecimal;

public record TicketPrice(BigDecimal basePrice, BigDecimal surcharge) {

    public BigDecimal total() {
        return basePrice.add(surcharge);
    }
}
