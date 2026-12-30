package com.jacobo.cinekt.catalog.domain.model.valueobjects;

import java.util.HashSet;
import java.util.List;

import com.jacobo.cinekt.shared.domain.model.exceptions.InvalidRequestException;

public record SeatLayout(List<SeatPlacement> placements) {

    public static final int MAX_ROWS = 26;
    public static final int MAX_COLUMNS = 40;

    public SeatLayout {
        if (placements == null || placements.isEmpty()) {
            throw new InvalidRequestException("A seat layout needs at least one seat");
        }
        var occupiedPositions = new HashSet<String>();
        for (var placement : placements) {
            if (placement == null || placement.seatType() == null) {
                throw new InvalidRequestException("Every seat needs a row, a column and a seat type");
            }
            if (placement.rowNumber() < 1 || placement.rowNumber() > MAX_ROWS) {
                throw new InvalidRequestException("Row " + placement.rowNumber() + " is outside 1-" + MAX_ROWS);
            }
            if (placement.columnNumber() < 1 || placement.columnNumber() > MAX_COLUMNS) {
                throw new InvalidRequestException(
                        "Column " + placement.columnNumber() + " is outside 1-" + MAX_COLUMNS);
            }
            if (!occupiedPositions.add(placement.rowNumber() + ":" + placement.columnNumber())) {
                throw new InvalidRequestException("Row " + placement.rowNumber() + ", column "
                        + placement.columnNumber() + " appears more than once in the layout");
            }
        }
        placements = List.copyOf(placements);
    }
}
