package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests compass arithmetic and the zone/alignment helpers used by the rules.
 */
class DirectionTest {

    private final Rect box = new Rect(100, 100, 40, 20);

    @Test
    @DisplayName("Clockwise rotation cycles N -> E -> S -> W and handles negative and full turns")
    void rotateClockwise() {
        assertEquals(Direction.EAST, Direction.NORTH.rotateClockwise(1));
        assertEquals(Direction.WEST, Direction.SOUTH.rotateClockwise(1));
        assertEquals(Direction.NORTH, Direction.NORTH.rotateClockwise(4));
        assertEquals(Direction.WEST, Direction.NORTH.rotateClockwise(-1));
    }

    @Test
    @DisplayName("opposite() turns 180 degrees")
    void opposite() {
        assertEquals(Direction.SOUTH, Direction.NORTH.opposite());
        assertEquals(Direction.WEST, Direction.EAST.opposite());
    }

    @Test
    @DisplayName("adjacentZone builds a strip of the given depth beyond each edge")
    void adjacentZones() {
        assertEquals(new Rect(100, 70, 40, 30), Direction.NORTH.adjacentZone(box, 30));
        assertEquals(new Rect(100, 120, 40, 30), Direction.SOUTH.adjacentZone(box, 30));
        assertEquals(new Rect(140, 100, 30, 20), Direction.EAST.adjacentZone(box, 30));
        assertEquals(new Rect(70, 100, 30, 20), Direction.WEST.adjacentZone(box, 30));
    }

    @Test
    @DisplayName("isAhead requires the target to be beyond the edge AND aligned with it")
    void isAhead() {
        assertTrue(Direction.SOUTH.isAhead(box, new Rect(110, 300, 10, 10)));
        assertFalse(Direction.SOUTH.isAhead(box, new Rect(300, 300, 10, 10)), "not aligned");
        assertFalse(Direction.NORTH.isAhead(box, new Rect(110, 300, 10, 10)), "wrong side");
        assertTrue(Direction.WEST.isAhead(box, new Rect(0, 105, 10, 10)));
        assertTrue(Direction.EAST.isAhead(box, new Rect(200, 90, 10, 20)));
    }

    @Test
    @DisplayName("Only NORTH and SOUTH are vertical")
    void vertical() {
        assertTrue(Direction.NORTH.isVertical());
        assertTrue(Direction.SOUTH.isVertical());
        assertFalse(Direction.EAST.isVertical());
    }
}
