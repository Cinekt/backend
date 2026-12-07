package com.jacobo.cinekt.catalog.domain.model.aggregates;

import java.time.LocalDate;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.MovieDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.Slug;
import com.jacobo.cinekt.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Entity
@Getter
public class Movie extends AuditableAbstractAggregateRoot<Movie> {

    @NotBlank
    @Size(max = 160)
    @Column(length = 160, nullable = false, unique = true)
    private String slug;

    @NotBlank
    @Size(max = 150)
    private String title;

    @NotBlank
    @Size(max = 2000)
    private String synopsis;

    @Positive
    private int durationMinutes;

    @NotBlank
    @Size(max = 10)
    private String rating;

    @NotBlank
    @Size(max = 50)
    private String genre;

    @Size(max = 255)
    private String posterKey;

    @Size(max = 100)
    private String director;

    @Size(max = 500)
    @Column(name = "cast_members")
    private String castMembers;

    @NotNull
    private LocalDate releaseDate;

    private boolean featured;

    private boolean upcoming;

    private boolean active;

    protected Movie() {
    }

    public Movie(MovieDetails details, Slug slug) {
        this.slug = slug.value();
        replaceDetailsWith(details);
        this.active = true;
    }

    public void updateDetails(MovieDetails details) {
        replaceDetailsWith(details);
    }

    public void deactivate() {
        this.active = false;
    }

    public void reactivate() {
        this.active = true;
    }

    private void replaceDetailsWith(MovieDetails details) {
        this.title = details.title();
        this.synopsis = details.synopsis();
        this.durationMinutes = details.durationMinutes();
        this.rating = details.rating();
        this.genre = details.genre();
        this.posterKey = details.posterKey();
        this.director = details.director();
        this.castMembers = details.castMembers();
        this.releaseDate = details.releaseDate();
        this.featured = details.featured();
        this.upcoming = details.upcoming();
    }
}
