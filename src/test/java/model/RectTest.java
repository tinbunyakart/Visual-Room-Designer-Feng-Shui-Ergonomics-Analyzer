package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests the geometry primitive used by every collision and clearance check.
 */
class RectTest {

    private final Rect base = new Rect(0, 0, 100, 50);

    @Test
    @DisplayName("Derived edges and center are computed from x, y, width, height")
    void derivedValues() {
        Rect r = new Rect(10, 20, 30, 40);
        assertEquals(40, r.right());
        assertEquals(60, r.bottom());
        assertEquals(25, r.centerX());
        assertEquals(40, r.centerY());
    }

    @Test
    @DisplayName("Overlapping rectangles intersect")
    void overlappingIntersect() {
        assertTrue(base.intersects(new Rect(90, 40, 20, 20)));
    }

    @Test
    @DisplayName("Rectangles touching only along an edge do NOT intersect (flush placement allowed)")
    void touchingEdgesDoNotIntersect() {
        assertFalse(base.intersects(new Rect(100, 0, 50, 50)));
        assertFalse(base.intersects(new Rect(0, 50, 100, 10)));
    }

    @Test
    @DisplayName("Disjoint rectangles do not intersect")
    void disjointDoNotIntersect() {
        assertFalse(base.intersects(new Rect(200, 200, 10, 10)));
    }

    @Test
    @DisplayName("contains accepts inner and edge-touching rectangles, rejects ones poking out")
    void containment() {
        assertTrue(base.contains(new Rect(10, 10, 20, 20)));
        assertTrue(base.contains(new Rect(0, 0, 100, 50)));
        assertFalse(base.contains(new Rect(-1, 0, 10, 10)));
        assertFalse(base.contains(new Rect(95, 0, 10, 10)));
    }

    @Test
    @DisplayName("Gaps measure empty space and are 0 when projections overlap")
    void gaps() {
        Rect right = new Rect(130, 0, 10, 10);
        assertEquals(30, base.horizontalGap(right));
        assertEquals(30, right.horizontalGap(base));
        assertEquals(0, base.verticalGap(right));
        assertEquals(20, base.verticalGap(new Rect(0, 70, 10, 10)));
    }

    @Test
    @DisplayName("Negative sizes and non-finite values are rejected")
    void invalidValuesRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Rect(0, 0, -1, 10));
        assertThrows(IllegalArgumentException.class, () -> new Rect(Double.NaN, 0, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Rect(0, Double.POSITIVE_INFINITY, 1, 1));
    }
}
