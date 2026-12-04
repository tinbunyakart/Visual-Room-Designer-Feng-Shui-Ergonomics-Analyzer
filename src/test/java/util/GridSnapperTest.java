package util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests rounding to the nearest grid line.
 */
class GridSnapperTest {

    @Test
    @DisplayName("Values round to the nearest multiple of the grid size")
    void snapsToNearest() {
        assertEquals(20, GridSnapper.snap(24));
        assertEquals(30, GridSnapper.snap(25));
        assertEquals(0, GridSnapper.snap(-4));
        assertEquals(75, GridSnapper.snap(80, 25));
    }

    @Test
    @DisplayName("Non-positive grid sizes are rejected")
    void invalidGrid() {
        assertThrows(IllegalArgumentException.class, () -> GridSnapper.snap(10, 0));
        assertThrows(IllegalArgumentException.class, () -> GridSnapper.snap(10, -5));
    }
}
