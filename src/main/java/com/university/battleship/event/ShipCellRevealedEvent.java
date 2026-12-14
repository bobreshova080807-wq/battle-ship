package com.university.battleship.event;

import com.university.battleship.model.Coordinate;

/**
 * Событие: мина выдала координату клетки корабля.
 */
public record ShipCellRevealedEvent(
        String shooterName,
        String victimName,
        Coordinate shipCell
) implements GameEvent {

    @Override
    public String describe() {
        return shooterName + " попал на мину и получил координату корабля: " + shipCell +
                " (теперь " + victimName + " знает об этой клетке)";
    }
}