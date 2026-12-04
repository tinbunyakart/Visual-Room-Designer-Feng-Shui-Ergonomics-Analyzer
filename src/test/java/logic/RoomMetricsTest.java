package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.Bed;
import model.Desk;
import model.Door;
import model.Rect;
import model.Room;

/**
 * Tests floor-area statistics, including overlap handling.
 */
class RoomMetricsTest {

    @Test
    @DisplayName("Empty room: all floor is usable")
    void emptyRoom() {
        Room room = new Room(400, 350, 0);
        assertEquals(140_000, RoomMetrics.floorArea(room));
        assertEquals(140_000, RoomMetrics.usableArea(room));
        assertEquals(1.0, RoomMetrics.usableRatio(room));
    }

    @Test
    @DisplayName("Furniture footprints are subtracted; doors and windows are not")
    void furnitureSubtracted() {
        Room room = new Room(400, 350, 0);
        room.addObject(new Bed(0, 0));
        room.addObject(new Door(250, 0));
        assertEquals(160 * 200, RoomMetrics.coveredArea(room));
    }

    @Test
    @DisplayName("Overlapping footprints are counted once (union area)")
    void overlapCountedOnce() {
        Room room = new Room(400, 350, 0);
        room.addObject(new Bed(0, 0));
        room.addObject(new Desk(100, 0));
        assertEquals(160 * 200 + 60 * 60, RoomMetrics.coveredArea(room));
    }

    @Test
    @DisplayName("unionArea handles disjoint, nested and empty inputs")
    void unionArea() {
        assertEquals(0, RoomMetrics.unionArea(List.of()));
        assertEquals(200, RoomMetrics.unionArea(List.of(new Rect(0, 0, 10, 10), new Rect(20, 0, 10, 10))));
        assertEquals(100, RoomMetrics.unionArea(List.of(new Rect(0, 0, 10, 10), new Rect(2, 2, 3, 3))));
    }
}
