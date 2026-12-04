package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests {@link Door} swing areas, {@link Window} light zones and wall mounting for every wall.
 */
class RoomStructureTest {

    private final Room room = new Room(400, 350, 0);

    @Test
    @DisplayName("Structures are Rotatable and Collidable but not Priceable")
    void capabilities() {
        Door door = new Door(0, 0);
        assertInstanceOf(Rotatable.class, door);
        assertInstanceOf(Collidable.class, door);
        assertFalse(door instanceof Priceable);
    }

    @Test
    @DisplayName("Door on the north wall (rotation 0) swings a door-width square southward into the room")
    void northDoorSwing() {
        Door door = new Door(100, 0);
        assertEquals(Direction.NORTH, door.getWallSide());
        assertEquals(new Rect(100, 10, 90, 90), door.getSwingArea().orElseThrow());
    }

    @Test
    @DisplayName("Door on the east wall (rotation 90) swings westward")
    void eastDoorSwing() {
        Door door = new Door("d", "Door", 390, 100, 90, 10, 90, true);
        assertEquals(Direction.EAST, door.getWallSide());
        assertEquals(new Rect(300, 100, 90, 90), door.getSwingArea().orElseThrow());
    }

    @Test
    @DisplayName("Door on the south wall (rotation 180) swings northward")
    void southDoorSwing() {
        Door door = new Door("d", "Door", 100, 340, 90, 10, 180, true);
        assertEquals(new Rect(100, 250, 90, 90), door.getSwingArea().orElseThrow());
    }

    @Test
    @DisplayName("Door on the west wall (rotation 270) swings eastward")
    void westDoorSwing() {
        Door door = new Door("d", "Door", 0, 100, 90, 10, 270, true);
        assertEquals(new Rect(10, 100, 90, 90), door.getSwingArea().orElseThrow());
    }

    @Test
    @DisplayName("An outward-opening door has no swing area inside the room")
    void outwardDoorHasNoSwing() {
        assertTrue(new Door("d", "Door", 100, 0, 90, 10, 0, false).getSwingArea().isEmpty());
    }

    @Test
    @DisplayName("isMountedOnWall is true only when touching the wall it faces away from")
    void wallMounting() {
        assertTrue(new Door(100, 0).isMountedOnWall(room));
        assertFalse(new Door(100, 50).isMountedOnWall(room));
        assertTrue(new Window("w", "Window", 390, 0, 120, 10, 90).isMountedOnWall(room));
    }

    @Test
    @DisplayName("Window light zone reaches LIGHT_DEPTH into the room and spreads sideways")
    void windowLightZone() {
        Window window = new Window(100, 0);
        Rect zone = window.getLightZone();
        assertEquals(new Rect(100 - Window.LIGHT_SPREAD, 10, 120 + 2 * Window.LIGHT_SPREAD, Window.LIGHT_DEPTH),
                zone);
    }

    @Test
    @DisplayName("Furniture may stand under a window, but a door may not overlap a window")
    void windowOverlap() {
        Window window = new Window(0, 0);
        assertTrue(window.canOverlap(new Desk(0, 0)));
        assertFalse(window.canOverlap(new Door(0, 0)));
    }
}
