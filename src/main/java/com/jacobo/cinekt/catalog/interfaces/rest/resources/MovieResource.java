package com.jacobo.cinekt.catalog.interfaces.rest.resources;

import java.time.LocalDate;

public record MovieResource(Long id, String slug, String title, String synopsis, int durationMinutes, String rating,
        String genre, String posterKey, String director, String cast, LocalDate releaseDate, boolean featured) {
}
