package com.university.battleship.io;

import com.university.battleship.model.*;

/**
 * Состояние мины для сохранения в JSON.
 *
 * <p>Хранит координаты мины и радиус взрыва.
 * Факт взрыва не сохраняется — вычисляется при восстановлении
 * по состоянию клетки на поле.
 *
 * @param coord  координаты мины
 * @param radius радиус взрыва
 */
public record MineState(
        Coordinate coord,
        int radius,
        boolean exploded
) {
    /**
     * Создаёт состояние мины из текущей мины.
     *
     * @param mine мина для сохранения
     * @return состояние мины
     */
    public static MineState fromMine(Mine mine){
        return new MineState(mine.coord(), mine.getRadius(), false);
    }
}
