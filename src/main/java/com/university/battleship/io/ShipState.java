package com.university.battleship.io;

import com.university.battleship.model.Coordinate;
import com.university.battleship.model.Ship;
import com.university.battleship.model.ShipType;

import java.util.List;

/**
 * Состояние корабля для сохранения в JSON.
 *
 * <p>Хранит тип корабля, его клетки и список подбитых клеток.
 * Факт потопления вычисляется при восстановлении: если все клетки
 * подбиты, корабль считается потопленным.
 *
 * @param type     тип корабля
 * @param cells    клетки, которые занимает корабль
 * @param hitCells список подбитых клеток
 */
public record ShipState(
        ShipType type,
        List<Coordinate> cells,
        List<Coordinate> hitCells
) {
    /**
     * Создаёт состояние корабля из текущего корабля.
     *
     * @param ship корабль для сохранения
     * @return состояние корабля
     */
    public static ShipState fromShip(Ship ship) {
        return new ShipState(
                ship.getType(),
                ship.getCells(),
                ship.getHitCells()
        );
    }
}