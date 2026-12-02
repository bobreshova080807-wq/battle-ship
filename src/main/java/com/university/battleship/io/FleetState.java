package com.university.battleship.io;

import com.university.battleship.model.Coordinate;
import com.university.battleship.model.Fleet;
import com.university.battleship.model.Mine;

import java.util.List;

/**
 * Состояние флота для сохранения в JSON.
 *
 * <p>Содержит список кораблей, мин и координаты выданных противнику мин.
 *
 * @param ships         список состояний кораблей
 * @param mines         список состояний мин
 * @param revealedMines координаты мин, выданных противнику через тральщик
 */
public record FleetState(
        List<ShipState> ships,
        List<MineState> mines,
        List<Coordinate> revealedMines
) {
    /**
     * Создаёт состояние флота из текущего флота игрока.
     *
     * @param fleet флот для сохранения
     * @return состояние флота
     */
    public static FleetState fromFleet(Fleet fleet){
        List<ShipState> ships = fleet.getShips().stream().map(ShipState::fromShip).toList();
        List<MineState> mines = fleet.getMines().stream().map(MineState::fromMine).toList();
        List<Coordinate> revealedMines = fleet.getMines().stream().filter(mine -> fleet.isMineRevealed(mine.coord())).map(Mine::getCoord).toList();

        return new FleetState(ships, mines, revealedMines);
    }
}
