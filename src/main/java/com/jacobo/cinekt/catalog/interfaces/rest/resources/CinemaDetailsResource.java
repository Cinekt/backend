package com.jacobo.cinekt.catalog.interfaces.rest.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CinemaDetailsResource(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 255) String address,
        @Size(max = 255) String imageKey) {
}
