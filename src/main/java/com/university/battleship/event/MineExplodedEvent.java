package com.university.battleship.event;

import com.university.battleship.model.Coordinate;

/**
 * Событие: мина сработала при попадании.
 *
 * <p>В отличие от предыдущих версий механики, мина больше не взрывается
 * по площади и не наносит урон кораблям в радиусе. Вместо этого она
 * выдаёт стреляющему координату одной клетки живого корабля противника
 * (не субмарины и не тральщика) через событие {@link ShipCellRevealedEvent}.
 *
 * <p>Это событие фиксирует сам факт срабатывания мины.
 *
 * @param shooterName имя игрока, который стрелял в мину
 * @param victimName  имя игрока, чья мина сработала
 * @param mineCoord   координата сработавшей мины
 */
public record MineExplodedEvent(
        String shooterName,
        String victimName,
        Coordinate mineCoord
) implements GameEvent {

    /**
     * Возвращает описание факта срабатывания мины.
     *
     * @return строка вида "Игрок попал на мину в А5!"
     */
    @Override
    public String describe() {
        return shooterName + " попал на мину в " + mineCoord + "!";
    }
}