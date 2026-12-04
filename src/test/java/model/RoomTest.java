package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests {@link Room} as the gatekeeper of all geometry changes: every add, move, rotate and resize
 * must keep objects inside the walls, and rejected changes must leave the room untouched.
 */
class RoomTest {

    private Room room;

    @BeforeEach
    void setUp() {
        room = new Room(400, 350, 20000);
    }

    @Test
    @DisplayName("Constructor rejects non-positive dimensions and negative budgets")
    void constructorValidation() {
        assertThrows(IllegalArgumentException.class, () -> new Room(0, 100, 0));
        assertThrows(IllegalArgumentException.class, () -> new Room(100, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Room(100, 100, -1));
        assertThrows(IllegalArgumentException.class, () -> room.setBudget(Double.NaN));
    }

    @Test
    @DisplayName("Objects inside the room are added; objects poking outside are rejected")
    void addObject() {
        assertTrue(room.addObject(new Bed(0, 0)));
        assertFalse(room.addObject(new Bed(300, 0)), "bed would extend to x=460");
        assertFalse(room.addObject(new Desk(-1, 0)));
        assertEquals(1, room.getObjectCount());
    }

    @Test
    @DisplayName("Adding null or a duplicate id throws")
    void addInvalid() {
        Bed bed = new Bed(0, 0);
        room.addObject(bed);
        assertThrows(IllegalArgumentException.class, () -> room.addObject(bed));
        assertThrows(NullPointerException.class, () -> room.addObject(null));
        assertThrows(IndexOutOfBoundsException.class, () -> room.insertObject(5, new Desk(0, 0)));
    }

    @Test
    @DisplayName("insertObject places an object at a specific index")
    void insertAtIndex() {
        Bed a = new Bed(0, 0);
        Desk b = new Desk(200, 0);
        Chair c = new Chair(300, 300);
        room.addObject(a);
        room.addObject(c);
        room.insertObject(1, b);
        assertEquals(List.of(a, b, c), room.getObjects());
        assertEquals(1, room.indexOf(b.getId()));
        assertEquals(-1, room.indexOf("missing"));
    }

    @Test
    @DisplayName("Removing an object by id works once; unknown ids return false")
    void removeObject() {
        Bed bed = new Bed(0, 0);
        room.addObject(bed);
        assertTrue(room.removeObject(bed.getId()));
        assertFalse(room.removeObject(bed.getId()));
        assertTrue(room.findById(bed.getId()).isEmpty());
    }

    @Test
    @DisplayName("Moving inside the room succeeds; moving out of bounds is rejected and nothing changes")
    void moveObject() {
        Desk desk = new Desk(0, 0);
        room.addObject(desk);
        assertTrue(room.moveObject(desk.getId(), 280, 290));
        assertEquals(280, desk.getX());
        assertFalse(room.moveObject(desk.getId(), 281, 0), "right edge would be 401");
        assertFalse(room.moveObject(desk.getId(), 0, Double.NaN));
        assertFalse(room.moveObject("missing", 0, 0));
        assertEquals(280, desk.getX());
        assertEquals(290, desk.getY());
    }

    @Test
    @DisplayName("Rotating 90 and 270 degrees near a wall would leave the room and is rejected; 180 is allowed")
    void rotationOutOfBoundsAtWall() {
        Wardrobe w = new Wardrobe("w", "Wardrobe", 0, 0, 200, 60, 0, 5000, 60);
        room.addObject(w);
        assertFalse(room.rotateObject(w.getId(), 90));
        assertEquals(0, w.getRotation());
        assertEquals(new Rect(0, 0, 200, 60), w.getBounds(), "rejected rotation must not change anything");
        assertFalse(room.rotateObject(w.getId(), 270));
        assertTrue(room.rotateObject(w.getId(), 180));
        assertEquals(Direction.NORTH, w.getFacing());
        assertEquals(new Rect(0, 0, 200, 60), w.getBounds());
    }

    @Test
    @DisplayName("Rotating in a corner where the swapped footprint pokes past the east wall is rejected")
    void rotationOutOfBoundsInCorner() {
        Bed bed = new Bed(240, 150);
        room.addObject(bed);
        assertFalse(room.rotateObject(bed.getId(), 90));
        assertFalse(room.rotateObjectClockwise(bed.getId()));
        assertEquals(0, bed.getRotation());
    }

    @Test
    @DisplayName("Rotating in open space turns around the center and keeps it fixed")
    void rotationAroundCenter() {
        Bed bed = new Bed(120, 75);
        room.addObject(bed);
        double cx = bed.getBounds().centerX();
        double cy = bed.getBounds().centerY();
        assertTrue(room.rotateObjectClockwise(bed.getId()));
        assertEquals(90, bed.getRotation());
        assertEquals(new Rect(100, 95, 200, 160), bed.getBounds());
        assertEquals(cx, bed.getBounds().centerX(), 1e-9);
        assertEquals(cy, bed.getBounds().centerY(), 1e-9);
        assertTrue(room.rotateObject(bed.getId(), -90));
        assertEquals(270, bed.getRotation());
    }

    @Test
    @DisplayName("Rotation by a non-multiple of 90 throws; unknown ids return false")
    void rotationInvalid() {
        Bed bed = new Bed(0, 0);
        room.addObject(bed);
        assertThrows(IllegalArgumentException.class, () -> room.rotateObject(bed.getId(), 45));
        assertFalse(room.rotateObject("missing", 90));
        assertFalse(room.rotateObjectClockwise("missing"));
    }

    @Test
    @DisplayName("Resize keeps the top-left corner and rejects sizes that leave the room or are not positive")
    void resizeObject() {
        Desk desk = new Desk(0, 0);
        room.addObject(desk);
        assertTrue(room.resizeObject(desk.getId(), 150, 70));
        assertEquals(150, desk.getWidth());
        assertFalse(room.resizeObject(desk.getId(), 500, 70));
        assertFalse(room.resizeObject(desk.getId(), 0, 70));
        assertFalse(room.resizeObject("missing", 10, 10));
        assertEquals(150, desk.getWidth());
    }

    @Test
    @DisplayName("setObjectPlacement applies position and rotation atomically with validation")
    void setPlacement() {
        Bed bed = new Bed(0, 0);
        room.addObject(bed);
        assertTrue(room.setObjectPlacement(bed.getId(), 10, 20, 90));
        assertEquals(new Rect(10, 20, 200, 160), bed.getBounds());
        assertFalse(room.setObjectPlacement(bed.getId(), 300, 0, 90));
        assertEquals(10, bed.getX());
    }

    @Test
    @DisplayName("Total cost sums only Priceable objects (doors and windows are free)")
    void totalCost() {
        room.addObject(new Bed(0, 0));
        room.addObject(new Desk(200, 0));
        room.addObject(new Door(250, 340));
        assertEquals(Bed.DEFAULT_PRICE + Desk.DEFAULT_PRICE, room.getTotalCost());
    }

    @Test
    @DisplayName("getObjects is read-only; getObjectsOfType filters by class or interface")
    void readOnlyViews() {
        Bed bed = new Bed(0, 0);
        room.addObject(bed);
        room.addObject(new Window(200, 0));
        assertThrows(UnsupportedOperationException.class, () -> room.getObjects().clear());
        assertEquals(1, room.getFurniture().size());
        assertEquals(2, room.getObjectsOfType(Collidable.class).size());
        assertSame(bed, room.getObjectsOfType(Bed.class).getFirst());
    }

    @Test
    @DisplayName("distanceToWall measures from each edge to the matching wall")
    void distanceToWall() {
        Rect r = new Rect(10, 20, 100, 50);
        assertEquals(20, room.distanceToWall(r, Direction.NORTH));
        assertEquals(280, room.distanceToWall(r, Direction.SOUTH));
        assertEquals(10, room.distanceToWall(r, Direction.WEST));
        assertEquals(290, room.distanceToWall(r, Direction.EAST));
    }
}
