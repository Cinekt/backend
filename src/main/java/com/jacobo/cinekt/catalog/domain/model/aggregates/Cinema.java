package com.jacobo.cinekt.catalog.domain.model.aggregates;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.CinemaDetails;
import com.jacobo.cinekt.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Entity
@Getter
public class Cinema extends AuditableAbstractAggregateRoot<Cinema> {

    @NotBlank
    @Size(max = 100)
    @Column(length = 100, nullable = false, unique = true)
    private String name;

    @NotBlank
    @Size(max = 255)
    private String address;

    @Size(max = 255)
    private String imageKey;

    private boolean active;

    protected Cinema() {
    }

    public Cinema(CinemaDetails details) {
        replaceDetailsWith(details);
        this.active = true;
    }

    public void updateDetails(CinemaDetails details) {
        replaceDetailsWith(details);
    }

    public void deactivate() {
        this.active = false;
    }

    public void reactivate() {
        this.active = true;
    }

    private void replaceDetailsWith(CinemaDetails details) {
        this.name = details.name();
        this.address = details.address();
        this.imageKey = details.imageKey();
    }
}
