package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import model.Direction;
import model.Door;
import model.Rect;
import model.Room;

/**
 * Tests the placement geometry used by drag-and-drop.
 */
class PlacementHelperTest {

    private final Room room = new Room(400, 350, 0);

    @Test
    @DisplayName("centeredAt puts the footprint's center on the point")
    void centered() {
        assertEquals(new Rect(120, 75, 160, 200), PlacementHelper.centeredAt(160, 200, 200, 175));
    }

    @Test
    @DisplayName("clampInside shifts a footprint poking past any wall back inside, keeping its size")
    void clamp() {
        assertEquals(new Rect(0, 0, 100, 60), PlacementHelper.clampInside(room, new Rect(-30, -5, 100, 60)));
        assertEquals(new Rect(300, 290, 100, 60), PlacementHelper.clampInside(room, new Rect(350, 330, 100, 60)));
        assertEquals(new Rect(50, 50, 100, 60), PlacementHelper.clampInside(room, new Rect(50, 50, 100, 60)));
    }

    @Test
    @DisplayName("snapToGrid rounds the top-left corner to the grid")
    void grid() {
        assertEquals(new Rect(20, 30, 7, 7), PlacementHelper.snapToGrid(new Rect(24, 26, 7, 7), 10));
    }

    @ParameterizedTest(name = "point ({0},{1}) -> {2} wall, rotation {3}")
    @CsvSource({
        "200, 5, NORTH, 0, 155, 0",
        "395, 100, EAST, 90, 390, 55",
        "200, 340, SOUTH, 180, 155, 340",
        "3, 200, WEST, 270, 0, 155"
    })
    @DisplayName("snapToWall picks the nearest wall, faces into the room and centers along the wall")
    void wallSnap(double px, double py, Direction wall, int rotation, double x, double y) {
        PlacementHelper.WallPlacement p = PlacementHelper.snapToWall(room, 90, 10, px, py);
        assertEquals(wall, p.wall());
        assertEquals(rotation, p.rotation());
        assertEquals(x, p.x());
        assertEquals(y, p.y());
        Door door = new Door("d", "Door", p.x(), p.y(), 90, 10, p.rotation(), true);
        assertEquals(wall, door.getWallSide());
        assertEquals(true, room.isInside(door.getBounds()));
    }

    @Test
    @DisplayName("Near a corner the structure is kept within the wall's length")
    void cornerClamp() {
        PlacementHelper.WallPlacement p = PlacementHelper.snapToWall(room, 90, 10, 395, 2);
        assertEquals(Direction.NORTH, p.wall());
        assertEquals(310, p.x());
    }
}
