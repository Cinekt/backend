package com.jacobo.cinekt.catalog.interfaces.rest.resources;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MovieDetailsResource(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 2000) String synopsis,
        @NotNull @Positive @Max(600) Integer durationMinutes,
        @NotBlank @Size(max = 10) String rating,
        @NotBlank @Size(max = 50) String genre,
        @Size(max = 255) String posterKey,
        @Size(max = 100) String director,
        @Size(max = 500) String cast,
        @NotNull LocalDate releaseDate,
        boolean featured,
        boolean upcoming) {
}
