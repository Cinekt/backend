package com.jacobo.cinekt.catalog.domain.model.valueobjects;

import java.time.LocalDate;

public record MovieDetails(String title, String synopsis, int durationMinutes, String rating, String genre,
        String posterKey, String director, String castMembers, LocalDate releaseDate, boolean featured,
        boolean upcoming) {
}
