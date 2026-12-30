package com.jacobo.cinekt.catalog.interfaces.rest.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ScreenDetailsResource(@NotBlank @Size(max = 50) String name) {
}
