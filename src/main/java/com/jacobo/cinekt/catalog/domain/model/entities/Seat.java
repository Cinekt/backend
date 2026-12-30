package com.jacobo.cinekt.catalog.domain.model.entities;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Screen;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatPlacement;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;

@Entity
@Getter
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_seats_screen_row_column",
        columnNames = { "screen_id", "seat_row", "seat_column" }))
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;

    @Column(name = "seat_row", nullable = false)
    private int rowNumber;

    @Column(name = "seat_column", nullable = false)
    private int columnNumber;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private SeatType seatType;

    protected Seat() {
    }

    public Seat(Screen screen, SeatPlacement placement) {
        this.screen = screen;
        this.rowNumber = placement.rowNumber();
        this.columnNumber = placement.columnNumber();
        this.seatType = placement.seatType();
    }
}
