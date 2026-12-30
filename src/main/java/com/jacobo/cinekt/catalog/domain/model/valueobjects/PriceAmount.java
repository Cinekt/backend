package com.jacobo.cinekt.catalog.domain.model.valueobjects;

import java.math.BigDecimal;

import com.jacobo.cinekt.shared.domain.model.exceptions.InvalidRequestException;

public record PriceAmount(BigDecimal value) {

    public static final BigDecimal MAX_VALUE = new BigDecimal("1000.00");

    public PriceAmount {
        if (value == null) {
            throw new InvalidRequestException("An amount is required");
        }
        if (value.signum() < 0) {
            throw new InvalidRequestException("An amount cannot be negative");
        }
        if (value.compareTo(MAX_VALUE) > 0) {
            throw new InvalidRequestException("An amount cannot exceed S/ " + MAX_VALUE);
        }
        if (value.stripTrailingZeros().scale() > 2) {
            throw new InvalidRequestException("An amount can have at most 2 decimals");
        }
        value = value.setScale(2);
    }

    public boolean isZero() {
        return value.signum() == 0;
    }
}
