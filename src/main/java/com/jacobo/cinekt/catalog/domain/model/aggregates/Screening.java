package com.jacobo.cinekt.catalog.domain.model.aggregates;

import java.time.Duration;
import java.time.Instant;

import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreeningFormat;
import com.jacobo.cinekt.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Getter
@Table(indexes = @Index(name = "idx_screenings_screen_start", columnList = "screen_id, start_time"))
public class Screening extends AuditableAbstractAggregateRoot<Screening> {

    public static final Duration CLEANING_TIME = Duration.ofMinutes(15);

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;

    @Column(nullable = false)
    private Instant startTime;

    @Column(nullable = false)
    private Instant endTime;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private ScreeningFormat format;

    protected Screening() {
    }

    public Screening(Movie movie, Screen screen, Instant startTime, ScreeningFormat format) {
        this.movie = movie;
        this.screen = screen;
        this.startTime = startTime;
        this.endTime = startTime.plus(Duration.ofMinutes(movie.getDurationMinutes())).plus(CLEANING_TIME);
        this.format = format;
    }
}
