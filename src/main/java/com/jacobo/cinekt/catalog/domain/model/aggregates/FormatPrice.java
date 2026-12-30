package com.jacobo.cinekt.catalog.domain.model.aggregates;

import java.math.BigDecimal;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.PriceAmount;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreeningFormat;
import com.jacobo.cinekt.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import com.jacobo.cinekt.shared.domain.model.exceptions.InvalidRequestException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;

@Entity
@Getter
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_format_prices_cinema_format", columnNames = { "cinema_id", "format" }))
public class FormatPrice extends AuditableAbstractAggregateRoot<FormatPrice> {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cinema_id", nullable = false)
    private Cinema cinema;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private ScreeningFormat format;

    @Column(precision = 8, scale = 2, nullable = false)
    private BigDecimal price;

    protected FormatPrice() {
    }

    public FormatPrice(Cinema cinema, ScreeningFormat format, PriceAmount price) {
        this.cinema = cinema;
        this.format = format;
        changePrice(price);
    }

    public void changePrice(PriceAmount price) {
        if (price.isZero()) {
            throw new InvalidRequestException("A ticket price must be greater than zero");
        }
        this.price = price.value();
    }
}
