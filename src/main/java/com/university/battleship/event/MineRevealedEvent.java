package com.university.battleship.event;

import com.university.battleship.model.Coordinate;

/**
 * Событие: тральщик при потоплении выдал координату мины противника.
 */
public record MineRevealedEvent(
        String shooterName,
        String victimName,
        Coordinate mineCoord
) implements GameEvent {

    @Override
    public String describe() {
        return shooterName + " потопил тральщик и выдал координату мины: " + mineCoord +
                " (теперь " + victimName + " знает об этой мине)";
    }
}