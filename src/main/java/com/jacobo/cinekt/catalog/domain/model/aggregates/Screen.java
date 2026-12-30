package com.jacobo.cinekt.catalog.domain.model.aggregates;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.jacobo.cinekt.catalog.domain.model.entities.Seat;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreenDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatLayout;
import com.jacobo.cinekt.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Entity
@Getter
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_screens_cinema_name", columnNames = { "cinema_id", "name" }))
public class Screen extends AuditableAbstractAggregateRoot<Screen> {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cinema_id", nullable = false)
    private Cinema cinema;

    @NotBlank
    @Size(max = 50)
    @Column(length = 50, nullable = false)
    private String name;

    private boolean active;

    @OneToMany(mappedBy = "screen", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("rowNumber ASC, columnNumber ASC")
    private List<Seat> seats = new ArrayList<>();

    protected Screen() {
    }

    public Screen(Cinema cinema, ScreenDetails details) {
        this.cinema = cinema;
        replaceDetailsWith(details);
        this.active = true;
    }

    public void updateDetails(ScreenDetails details) {
        replaceDetailsWith(details);
    }

    public void deactivate() {
        this.active = false;
    }

    public void reactivate() {
        this.active = true;
    }

    public void clearLayout() {
        seats.clear();
    }

    public void applyLayout(SeatLayout layout) {
        if (!seats.isEmpty()) {
            throw new IllegalStateException("The current layout of screen " + getId() + " must be cleared first");
        }
        layout.placements().forEach(placement -> seats.add(new Seat(this, placement)));
    }

    public List<Seat> getSeats() {
        return Collections.unmodifiableList(seats);
    }

    private void replaceDetailsWith(ScreenDetails details) {
        this.name = details.name();
    }
}
