package com.jacobo.cinekt.catalog.interfaces.rest.resources;

import java.util.Date;

public record CinemaAdministrationResource(Long id, String name, String address, String imageKey, boolean active,
        Date createdAt, Date updatedAt) {
}
