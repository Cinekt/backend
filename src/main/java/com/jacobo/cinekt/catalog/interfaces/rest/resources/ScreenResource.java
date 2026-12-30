package com.jacobo.cinekt.catalog.interfaces.rest.resources;

import java.util.Date;

public record ScreenResource(Long id, Long cinemaId, String name, boolean active, Date createdAt, Date updatedAt) {
}
