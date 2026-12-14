package com.university.battleship.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShipTest {

    @Test
    void constructor_validShip_createdSuccessfully() {
        List<Coordinate> cells = List.of(
                new Coordinate(0, 0), new Coordinate(0, 1),
                new Coordinate(0, 2), new Coordinate(0, 3)
        );
        Ship ship = new Ship(ShipType.BATTLESHIP, cells);

        assertEquals(ShipType.BATTLESHIP, ship.getType());
        assertEquals(4, ship.getCells().size());
        assertEquals(4, ship.getHealth());
        assertFalse(ship.isSunk());
    }

    @Test
    void constructor_wrongSize_throwsException() {
        List<Coordinate> cells = List.of(new Coordinate(0, 0), new Coordinate(0, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Ship(ShipType.BATTLESHIP, cells));
    }

    @Test
    void hit_singleCellShip_sinksImmediately() {
        Ship submarine = new Ship(ShipType.SUBMARINE, List.of(new Coordinate(5, 5)));

        assertFalse(submarine.isSunk());
        boolean sunk = submarine.hit(new Coordinate(5, 5));

        assertTrue(sunk);
        assertTrue(submarine.isSunk());
        assertEquals(0, submarine.getHealth());
    }

    @Test
    void hit_multiCellShip_sinksAfterAllHits() {
        Ship destroyer = new Ship(ShipType.DESTROYER,
                List.of(new Coordinate(2, 2), new Coordinate(2, 3)));

        assertFalse(destroyer.isSunk());

        boolean firstHit = destroyer.hit(new Coordinate(2, 2));
        assertFalse(firstHit);
        assertFalse(destroyer.isSunk());
        assertEquals(1, destroyer.getHealth());

        boolean secondHit = destroyer.hit(new Coordinate(2, 3));
        assertTrue(secondHit);
        assertTrue(destroyer.isSunk());
        assertEquals(0, destroyer.getHealth());
    }

    @Test
    void hit_duplicateHit_doesNotCountTwice() {
        Ship submarine = new Ship(ShipType.SUBMARINE, List.of(new Coordinate(5, 5)));

        submarine.hit(new Coordinate(5, 5));
        assertTrue(submarine.isSunk());

        // Повторный hit не должен ломать состояние
        submarine.hit(new Coordinate(5, 5));
        assertTrue(submarine.isSunk());
        assertEquals(0, submarine.getHealth());
    }

    @Test
    void hit_missCell_returnsFalse() {
        Ship ship = new Ship(ShipType.BOAT, List.of(new Coordinate(5, 5)));

        boolean hit = ship.hit(new Coordinate(0, 0));
        assertFalse(hit);
        assertFalse(ship.isSunk());
    }

    @Test
    void contains_correctCoordinates() {
        Ship ship = new Ship(ShipType.DESTROYER,
                List.of(new Coordinate(2, 2), new Coordinate(2, 3)));

        assertTrue(ship.contains(new Coordinate(2, 2)));
        assertTrue(ship.contains(new Coordinate(2, 3)));
        assertFalse(ship.contains(new Coordinate(2, 4)));
    }

    @Test
    void getHitCells_returnsOnlyHitCells() {
        Ship ship = new Ship(ShipType.DESTROYER,
                List.of(new Coordinate(2, 2), new Coordinate(2, 3)));

        ship.hit(new Coordinate(2, 2));
        List<Coordinate> hitCells = ship.getHitCells();

        assertEquals(1, hitCells.size());
        assertTrue(hitCells.contains(new Coordinate(2, 2)));
    }

    @Test
    void isSubmarine_and_isMinesweeper() {
        Ship sub = new Ship(ShipType.SUBMARINE, List.of(new Coordinate(0, 0)));
        Ship mine = new Ship(ShipType.MINESWEEPER,
                List.of(new Coordinate(0, 0), new Coordinate(0, 1)));

        assertTrue(sub.isSubmarine());
        assertFalse(sub.isMinesweeper());
        assertFalse(mine.isSubmarine());
        assertTrue(mine.isMinesweeper());
    }
}