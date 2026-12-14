package com.university.battleship.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KnowledgeTest {

    @Test
    void constructor_allCellsAreWater() {
        Knowledge k = new Knowledge();

        for (int r = 0; r < Coordinate.BOARD_SIZE; r++) {
            for (int c = 0; c < Coordinate.BOARD_SIZE; c++) {
                assertEquals(CellState.WATER, k.getState(new Coordinate(r, c)));
                assertFalse(k.isShot(new Coordinate(r, c)));
            }
        }
    }

    @Test
    void update_changesState() {
        Knowledge k = new Knowledge();
        Coordinate coord = new Coordinate(3, 3);

        k.update(coord, CellState.MISS);
        assertEquals(CellState.MISS, k.getState(coord));
        assertTrue(k.isShot(coord));

        k.update(coord, CellState.HIT);
        assertEquals(CellState.HIT, k.getState(coord));
    }

    @Test
    void isShot_detectsAllShotStates() {
        Knowledge k = new Knowledge();
        Coordinate c = new Coordinate(5, 5);

        assertFalse(k.isShot(c));

        k.update(c, CellState.MISS);
        assertTrue(k.isShot(c));

        k.update(c, CellState.WATER);
        assertFalse(k.isShot(c));

        k.update(c, CellState.HIT);
        assertTrue(k.isShot(c));

        k.update(c, CellState.SUNK);
        assertTrue(k.isShot(c));

        k.update(c, CellState.MINE_EXPLODED);
        assertTrue(k.isShot(c));

        k.update(c, CellState.KNOWN_MINE);
        assertTrue(k.isShot(c));
    }

    @Test
    void getShotCells_countsCorrectly() {
        Knowledge k = new Knowledge();

        k.update(new Coordinate(0, 0), CellState.MISS);
        k.update(new Coordinate(1, 1), CellState.HIT);
        k.update(new Coordinate(2, 2), CellState.SUNK);
        k.update(new Coordinate(3, 3), CellState.WATER); // не считается

        assertEquals(3, k.getShotCells());
    }

    @Test
    void update_multipleCells_independently() {
        Knowledge k = new Knowledge();

        k.update(new Coordinate(0, 0), CellState.HIT);
        k.update(new Coordinate(1, 1), CellState.MISS);

        assertEquals(CellState.HIT, k.getState(new Coordinate(0, 0)));
        assertEquals(CellState.MISS, k.getState(new Coordinate(1, 1)));
        assertEquals(CellState.WATER, k.getState(new Coordinate(2, 2)));
    }
}