package com.jacobo.cinekt.catalog.domain.model.aggregates;

import java.math.BigDecimal;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.PriceAmount;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatType;
import com.jacobo.cinekt.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;

@Entity
@Getter
public class SeatTypeSurcharge extends AuditableAbstractAggregateRoot<SeatTypeSurcharge> {

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false, unique = true)
    private SeatType seatType;

    @Column(precision = 8, scale = 2, nullable = false)
    private BigDecimal surcharge;

    protected SeatTypeSurcharge() {
    }

    public SeatTypeSurcharge(SeatType seatType, PriceAmount surcharge) {
        this.seatType = seatType;
        changeSurcharge(surcharge);
    }

    public void changeSurcharge(PriceAmount surcharge) {
        this.surcharge = surcharge.value();
    }
}
