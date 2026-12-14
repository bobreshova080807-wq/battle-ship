package com.university.battleship.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CoordinateTest {

    @Test
    void constructor_validCoordinates() {
        Coordinate c = new Coordinate(0, 0);
        assertEquals(0, c.row());
        assertEquals(0, c.col());

        Coordinate c2 = new Coordinate(9, 9);
        assertEquals(9, c2.row());
        assertEquals(9, c2.col());
    }

    @Test
    void constructor_outOfBounds_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new Coordinate(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Coordinate(0, -1));
        assertThrows(IllegalArgumentException.class, () -> new Coordinate(10, 0));
        assertThrows(IllegalArgumentException.class, () -> new Coordinate(0, 10));
    }

    @Test
    void equals_and_hashCode_workCorrectly() {
        Coordinate c1 = new Coordinate(3, 5);
        Coordinate c2 = new Coordinate(3, 5);
        Coordinate c3 = new Coordinate(3, 6);

        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
        assertNotEquals(c1, c3);
    }

    @Test
    void offset_validShift_returnsNewCoordinate() {
        Coordinate c = new Coordinate(5, 5);
        Coordinate shifted = c.offset(1, 1);

        assertNotNull(shifted);
        assertEquals(6, shifted.row());
        assertEquals(6, shifted.col());
    }

    @Test
    void offset_outOfBounds_returnsNull() {
        Coordinate c = new Coordinate(0, 0);
        assertNull(c.offset(-1, 0));
        assertNull(c.offset(0, -1));

        Coordinate c2 = new Coordinate(9, 9);
        assertNull(c2.offset(1, 0));
        assertNull(c2.offset(0, 1));
    }

    @Test
    void neighbors_returnsUpTo4AdjacentCells() {
        Coordinate center = new Coordinate(5, 5);
        List<Coordinate> neighbors = center.neighbors();

        assertEquals(4, neighbors.size());
        assertTrue(neighbors.contains(new Coordinate(4, 5)));
        assertTrue(neighbors.contains(new Coordinate(6, 5)));
        assertTrue(neighbors.contains(new Coordinate(5, 4)));
        assertTrue(neighbors.contains(new Coordinate(5, 6)));
    }

    @Test
    void neighbors_corner_returnsOnly2Cells() {
        Coordinate corner = new Coordinate(0, 0);
        List<Coordinate> neighbors = corner.neighbors();

        assertEquals(2, neighbors.size());
        assertTrue(neighbors.contains(new Coordinate(1, 0)));
        assertTrue(neighbors.contains(new Coordinate(0, 1)));
    }

    @Test
    void inRadius_radius1_returns3x3Area() {
        Coordinate center = new Coordinate(5, 5);
        List<Coordinate> area = center.inRadius(1);

        assertEquals(9, area.size());
        assertTrue(area.contains(new Coordinate(4, 4)));
        assertTrue(area.contains(new Coordinate(5, 5)));
        assertTrue(area.contains(new Coordinate(6, 6)));
    }

    @Test
    void inRadius_atCorner_clipsToBoard() {
        Coordinate corner = new Coordinate(0, 0);
        List<Coordinate> area = corner.inRadius(1);

        // Должно быть 4 клетки: (0,0), (0,1), (1,0), (1,1)
        assertEquals(4, area.size());
        assertTrue(area.contains(new Coordinate(0, 0)));
        assertTrue(area.contains(new Coordinate(0, 1)));
        assertTrue(area.contains(new Coordinate(1, 0)));
        assertTrue(area.contains(new Coordinate(1, 1)));
    }
}