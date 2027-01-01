package com.jacobo.cinekt.booking.domain.model.entities;

import java.math.BigDecimal;

import com.jacobo.cinekt.booking.domain.model.aggregates.Booking;
import com.jacobo.cinekt.booking.domain.model.valueobjects.SeatHold;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_booking_seats_screening_seat",
        columnNames = { "screening_id", "seat_id" }))
public class BookingSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(name = "screening_id", nullable = false)
    private Long screeningId;

    @Column(name = "seat_id", nullable = false)
    private Long seatId;

    @Column(precision = 8, scale = 2, nullable = false)
    private BigDecimal price;

    protected BookingSeat() {
    }

    public BookingSeat(Booking booking, SeatHold hold) {
        this.booking = booking;
        this.screeningId = booking.getScreeningId();
        this.seatId = hold.seatId();
        this.price = hold.price();
    }
}
