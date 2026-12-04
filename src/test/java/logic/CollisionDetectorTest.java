package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.Bed;
import model.Chair;
import model.Desk;
import model.Door;
import model.Rect;
import model.Room;
import model.RoomObject;
import model.Wardrobe;
import model.Window;

/**
 * Tests overlap and out-of-bounds detection, including the allowed exceptions
 * (chair under desk, furniture under window).
 */
class CollisionDetectorTest {

    private Room room;

    @BeforeEach
    void setUp() {
        room = new Room(400, 350, 0);
    }

    @Test
    @DisplayName("Two overlapping furniture items form one collision pair")
    void overlappingFurnitureCollides() {
        Bed bed = new Bed(0, 0);
        Desk desk = new Desk(100, 100);
        room.addObject(bed);
        room.addObject(desk);
        List<CollisionDetector.Collision> collisions = CollisionDetector.findAllCollisions(room);
        assertEquals(1, collisions.size());
        assertSame(bed, collisions.getFirst().first());
        assertSame(desk, collisions.getFirst().second());
    }

    @Test
    @DisplayName("Furniture placed flush (touching edges) does not collide")
    void flushPlacementIsFine() {
        room.addObject(new Bed(0, 0));
        room.addObject(new Desk(160, 0));
        assertTrue(CollisionDetector.findAllCollisions(room).isEmpty());
    }

    @Test
    @DisplayName("A chair tucked under a desk is allowed")
    void chairUnderDeskAllowed() {
        room.addObject(new Desk(0, 0));
        room.addObject(new Chair(35, 30));
        assertTrue(CollisionDetector.findAllCollisions(room).isEmpty());
    }

    @Test
    @DisplayName("A chair overlapping a bed is still a collision")
    void chairOnBedCollides() {
        room.addObject(new Bed(0, 0));
        room.addObject(new Chair(35, 30));
        assertEquals(1, CollisionDetector.findAllCollisions(room).size());
    }

    @Test
    @DisplayName("A desk under a window is allowed, but furniture in a doorway collides")
    void structureOverlaps() {
        room.addObject(new Window(0, 0));
        room.addObject(new Desk(0, 0));
        assertTrue(CollisionDetector.findAllCollisions(room).isEmpty());

        room.addObject(new Door(250, 0));
        room.addObject(new Wardrobe(250, 0));
        assertEquals(1, CollisionDetector.findAllCollisions(room).size());
    }

    @Test
    @DisplayName("findCollisions ignores the subject itself, so moving an object can be pre-checked")
    void findCollisionsIgnoresSelf() {
        Bed bed = new Bed(0, 0);
        Desk desk = new Desk(200, 0);
        room.addObject(bed);
        room.addObject(desk);
        assertTrue(CollisionDetector.findCollisions(room, bed, bed.getBounds()).isEmpty());
        List<RoomObject> hits = CollisionDetector.findCollisions(room, bed, new Rect(100, 0, 160, 200));
        assertEquals(List.of(desk), hits);
    }

    @Test
    @DisplayName("canPlace requires a free spot inside the room")
    void canPlace() {
        Bed bed = new Bed(0, 0);
        room.addObject(bed);
        Desk desk = new Desk(200, 0);
        assertTrue(CollisionDetector.canPlace(room, desk, desk.getBounds()));
        assertFalse(CollisionDetector.canPlace(room, desk, new Rect(100, 0, 120, 60)), "overlaps bed");
        assertFalse(CollisionDetector.canPlace(room, desk, new Rect(300, 0, 120, 60)), "outside room");
        assertFalse(CollisionDetector.isWithinRoom(room, new Rect(-5, 0, 10, 10)));
    }

    @Test
    @DisplayName("A room built through validated methods never contains out-of-bounds objects")
    void noOutOfBoundsInValidRoom() {
        room.addObject(new Bed(240, 150));
        assertTrue(CollisionDetector.findOutOfBounds(room).isEmpty());
    }

    @Test
    @DisplayName("Three mutually overlapping objects produce three pairs, each reported once")
    void eachPairOnce() {
        room.addObject(new Bed(0, 0));
        room.addObject(new Bed(10, 10));
        room.addObject(new Bed(20, 20));
        assertEquals(3, CollisionDetector.findAllCollisions(room).size());
    }
}
