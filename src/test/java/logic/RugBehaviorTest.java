package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.Bed;
import model.CoffeeTable;
import model.Door;
import model.Rect;
import model.Room;
import model.Rug;
import model.Sofa;
import model.Wardrobe;

/**
 * Tests that a {@link Rug} behaves as a walkable floor covering across the logic layer: furniture on
 * top of it causes no false collisions, it is not an obstacle for walkways or door swings, it does not
 * reduce the usable floor area, yet it must stay inside the walls and still costs money.
 */
class RugBehaviorTest {

    private final Room room = new Room(500, 400, 0);

    @Test
    @DisplayName("Furniture standing on a rug causes no collision")
    void furnitureOnRugNoCollision() {
        room.addObject(new Rug(100, 100));
        Sofa sofa = new Sofa(100, 100);
        room.addObject(sofa);
        room.addObject(new CoffeeTable(150, 200));
        assertTrue(CollisionDetector.findAllCollisions(room).isEmpty());
        assertTrue(CollisionDetector.findCollisions(room, sofa, sofa.getBounds()).isEmpty());
        assertTrue(new CollisionRule().evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("A rug placed after (on top of the list) the furniture still does not collide")
    void orderDoesNotMatter() {
        room.addObject(new Bed(0, 0));
        Rug rug = new Rug(0, 50);
        room.addObject(rug);
        assertTrue(CollisionDetector.canPlace(room, rug, rug.getBounds()));
        assertTrue(CollisionDetector.findAllCollisions(room).isEmpty());
    }

    @Test
    @DisplayName("Two overlapping rugs are reported as a collision")
    void stackedRugsCollide() {
        room.addObject(new Rug(0, 0));
        room.addObject(new Rug(100, 100));
        assertEquals(1, CollisionDetector.findAllCollisions(room).size());
    }

    @Test
    @DisplayName("A rug must stay inside the walls: placing or moving it outside is rejected")
    void rugStaysInsideRoom() {
        assertFalse(room.addObject(new Rug(400, 0)));
        Rug rug = new Rug(0, 0);
        assertTrue(room.addObject(rug));
        assertFalse(room.moveObject(rug.getId(), 350, 0));
        assertFalse(CollisionDetector.canPlace(room, rug, new Rect(350, 0, 200, 140)));
        assertTrue(CollisionDetector.findOutOfBounds(room).isEmpty());
    }

    @Test
    @DisplayName("A rug is not an obstacle for walkway checks")
    void walkwayIgnoresRug() {
        room.addObject(new Wardrobe(0, 0));
        room.addObject(new Rug(0, 80));
        room.addObject(new Bed(250, 0));
        room.addObject(new Rug(260, 230));
        assertTrue(new WalkwayRule().evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("A rug inside a door's swing area does not block the door")
    void doorSwingIgnoresRug() {
        room.addObject(new Door("door", "Door", 100, 0, 90, 10, 0, true));
        room.addObject(new Rug(80, 10));
        assertTrue(new DoorClearanceRule().evaluate(room).isEmpty());
        assertTrue(new CollisionRule().evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("Rugs do not reduce usable floor area, but furniture on them does")
    void metricsIgnoreRug() {
        room.addObject(new Rug(0, 0));
        assertEquals(0, RoomMetrics.coveredArea(room), 1e-6);
        room.addObject(new CoffeeTable(0, 0));
        assertEquals(CoffeeTable.DEFAULT_WIDTH * CoffeeTable.DEFAULT_HEIGHT, RoomMetrics.coveredArea(room), 1e-6);
    }

    @Test
    @DisplayName("A rug still counts toward the budget")
    void rugCountsTowardBudget() {
        Room tight = new Room(500, 400, 1000);
        tight.addObject(new Rug(0, 0));
        assertEquals(Rug.DEFAULT_PRICE, tight.getTotalCost());
        assertEquals(1, new BudgetRule().evaluate(tight).size());
    }
}
