package com.university.battleship.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FleetTest {

    @Test
    void getShipAt_findsShipByCoordinate() {
        Ship ship = new Ship(ShipType.DESTROYER,
                List.of(new Coordinate(2, 2), new Coordinate(2, 3)));
        Fleet fleet = new Fleet(List.of(ship), List.of());

        assertEquals(ship, fleet.getShipAt(new Coordinate(2, 2)));
        assertEquals(ship, fleet.getShipAt(new Coordinate(2, 3)));
        assertNull(fleet.getShipAt(new Coordinate(0, 0)));
    }

    @Test
    void getMineAt_findsMineByCoordinate() {
        Mine mine = new Mine(new Coordinate(5, 5));
        Fleet fleet = new Fleet(List.of(), List.of(mine));

        assertEquals(mine, fleet.getMineAt(new Coordinate(5, 5)));
        assertNull(fleet.getMineAt(new Coordinate(0, 0)));
    }

    @Test
    void allShipsSunk_returnsTrueWhenAllSunk() {
        Ship ship1 = new Ship(ShipType.SUBMARINE, List.of(new Coordinate(0, 0)));
        Ship ship2 = new Ship(ShipType.SUBMARINE, List.of(new Coordinate(1, 1)));

        ship1.hit(new Coordinate(0, 0));
        ship2.hit(new Coordinate(1, 1));

        Fleet fleet = new Fleet(List.of(ship1, ship2), List.of());
        assertTrue(fleet.allShipsSunk());
    }

    @Test
    void allShipsSunk_returnsFalseWhenAnyAlive() {
        Ship ship1 = new Ship(ShipType.SUBMARINE, List.of(new Coordinate(0, 0)));
        Ship ship2 = new Ship(ShipType.SUBMARINE, List.of(new Coordinate(1, 1)));

        ship1.hit(new Coordinate(0, 0));
        // ship2 не потоплен

        Fleet fleet = new Fleet(List.of(ship1, ship2), List.of());
        assertFalse(fleet.allShipsSunk());
    }

    @Test
    void allShipsSunk_emptyFleet_returnsFalse() {
        Fleet fleet = new Fleet(List.of(), List.of());
        assertTrue(fleet.allShipsSunk());
    }

    @Test
    void getAliveShipsCount_countsCorrectly() {
        Ship ship1 = new Ship(ShipType.SUBMARINE, List.of(new Coordinate(0, 0)));
        Ship ship2 = new Ship(ShipType.SUBMARINE, List.of(new Coordinate(1, 1)));
        Ship ship3 = new Ship(ShipType.SUBMARINE, List.of(new Coordinate(2, 2)));

        ship1.hit(new Coordinate(0, 0));
        ship3.hit(new Coordinate(2, 2));

        Fleet fleet = new Fleet(List.of(ship1, ship2, ship3), List.of());
        assertEquals(1, fleet.getAliveShipsCount());
    }

    @Test
    void getShips_and_getMines_returnUnmodifiableLists() {
        Fleet fleet = new Fleet(
                List.of(new Ship(ShipType.SUBMARINE, List.of(new Coordinate(0, 0)))),
                List.of(new Mine(new Coordinate(5, 5)))
        );

        assertThrows(UnsupportedOperationException.class,
                () -> fleet.getShips().add(null));
        assertThrows(UnsupportedOperationException.class,
                () -> fleet.getMines().add(null));
    }
}