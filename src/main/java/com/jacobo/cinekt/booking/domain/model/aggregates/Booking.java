package com.jacobo.cinekt.booking.domain.model.aggregates;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

import com.jacobo.cinekt.booking.domain.model.entities.BookingSeat;
import com.jacobo.cinekt.booking.domain.model.valueobjects.BookingStatus;
import com.jacobo.cinekt.booking.domain.model.valueobjects.SeatHold;
import com.jacobo.cinekt.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import com.jacobo.cinekt.shared.domain.model.exceptions.InvalidRequestException;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceConflictException;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Getter
@Table(indexes = {
        @Index(name = "idx_bookings_status_hold_expires_at", columnList = "status, hold_expires_at"),
        @Index(name = "idx_bookings_user_id", columnList = "user_id") })
public class Booking extends AuditableAbstractAggregateRoot<Booking> {

    public static final Duration HOLD_DURATION = Duration.ofMinutes(5);
    public static final int MAX_SEATS = 10;

    @Column(name = "screening_id", nullable = false)
    private Long screeningId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private BookingStatus status;

    @Column(nullable = false)
    private Instant holdExpiresAt;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BookingSeat> seats = new ArrayList<>();

    protected Booking() {
    }

    public Booking(Long screeningId, Long userId, List<SeatHold> holds, Instant now) {
        this.screeningId = Objects.requireNonNull(screeningId, "A booking needs a screening");
        this.userId = Objects.requireNonNull(userId, "A booking needs a user");
        validateSeatCount(holds);
        validateNoRepeatedSeats(holds);
        this.status = BookingStatus.HELD;
        this.holdExpiresAt = now.plus(HOLD_DURATION);
        holds.forEach(hold -> seats.add(new BookingSeat(this, hold)));
    }

    public boolean isExpired(Instant now) {
        return status == BookingStatus.HELD && !now.isBefore(holdExpiresAt);
    }

    public void confirm(Instant now) {
        requireHeld("confirmed");
        if (isExpired(now)) {
            throw new ResourceConflictException(
                    "The hold of booking " + getId() + " has expired; the seats must be selected again");
        }
        this.status = BookingStatus.CONFIRMED;
    }

    public void release() {
        requireHeld("released");
        this.status = BookingStatus.RELEASED;
        seats.clear();
    }

    public BigDecimal total() {
        return seats.stream().map(BookingSeat::getPrice).reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    public List<BookingSeat> getSeats() {
        return Collections.unmodifiableList(seats);
    }

    private void requireHeld(String action) {
        if (status != BookingStatus.HELD) {
            throw new ResourceConflictException(
                    "Booking " + getId() + " is " + status + " and cannot be " + action);
        }
    }

    private static void validateSeatCount(List<SeatHold> holds) {
        if (holds == null || holds.isEmpty() || holds.size() > MAX_SEATS) {
            throw new InvalidRequestException("A booking must hold between 1 and " + MAX_SEATS + " seats");
        }
    }

    private static void validateNoRepeatedSeats(List<SeatHold> holds) {
        var seatIds = new HashSet<Long>();
        holds.forEach(hold -> {
            if (!seatIds.add(hold.seatId())) {
                throw new InvalidRequestException("Seat " + hold.seatId() + " appears more than once");
            }
        });
    }
}
