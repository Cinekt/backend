package com.jacobo.cinekt.catalog.interfaces.acl;

import java.util.List;

public record ScreeningSeatMap(Long screeningId, int rows, int columns, List<ScreeningSeat> seats) {
}
