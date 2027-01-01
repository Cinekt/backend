package com.jacobo.cinekt.catalog.interfaces.acl;

import java.math.BigDecimal;

public record ScreeningSeat(Long seatId, int row, int column, String seatType, BigDecimal price) {
}
