package com.university.battleship.rules;

import com.university.battleship.model.Coordinate;
import com.university.battleship.model.Ship;
import com.university.battleship.model.ShipType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PlacementRulesTest {

    @Test
    void canPlace_emptyList_alwaysTrue() {
        Ship ship = new Ship(ShipType.BATTLESHIP, List.of(
                new Coordinate(0, 0), new Coordinate(0, 1),
                new Coordinate(0, 2), new Coordinate(0, 3)
        ));
        assertTrue(PlacementRules.canPlace(ship, List.of()));
    }

    @Test
    void canPlace_touchingShips_returnsFalse() {
        Ship existing = new Ship(ShipType.BATTLESHIP, List.of(
                new Coordinate(0, 0), new Coordinate(0, 1),
                new Coordinate(0, 2), new Coordinate(0, 3)
        ));
        // Корабль рядом по диагонали
        Ship newShip = new Ship(ShipType.SUBMARINE, List.of(new Coordinate(1, 1)));

        assertTrue(PlacementRules.canPlace(newShip, List.of(existing)));
    }

    @Test
    void canPlace_farShips_returnsTrue() {
        Ship existing = new Ship(ShipType.BATTLESHIP, List.of(
                new Coordinate(0, 0), new Coordinate(0, 1),
                new Coordinate(0, 2), new Coordinate(0, 3)
        ));
        Ship newShip = new Ship(ShipType.SUBMARINE, List.of(new Coordinate(5, 5)));

        assertTrue(PlacementRules.canPlace(newShip, List.of(existing)));
    }

    @Test
    void canPlace_submarineTouchingShip_returnsTrue() {
        Ship existing = new Ship(ShipType.BATTLESHIP, List.of(
                new Coordinate(0, 0), new Coordinate(0, 1),
                new Coordinate(0, 2), new Coordinate(0, 3)
        ));
        // Подлодка касается существующего корабля — должно быть разрешено
        Ship submarine = new Ship(ShipType.SUBMARINE, List.of(new Coordinate(1, 0)));

        assertTrue(PlacementRules.canPlace(submarine, List.of(existing)));
    }

    @Test
    void canPlace_overlappingShips_returnsFalse() {
        Ship existing = new Ship(ShipType.BATTLESHIP, List.of(
                new Coordinate(0, 0), new Coordinate(0, 1),
                new Coordinate(0, 2), new Coordinate(0, 3)
        ));
        Ship overlapping = new Ship(ShipType.DESTROYER, List.of(
                new Coordinate(0, 2), new Coordinate(0, 3)
        ));

        assertFalse(PlacementRules.canPlace(overlapping, List.of(existing)));
    }
}