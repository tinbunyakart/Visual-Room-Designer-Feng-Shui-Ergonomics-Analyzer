package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.Chair;
import model.Door;
import model.Room;
import model.RuleViolation;
import model.Severity;
import model.Wardrobe;

/**
 * Tests that furniture inside an inward door's swing area is reported, for doors on any wall.
 */
class DoorClearanceRuleTest {

    private final DoorClearanceRule rule = new DoorClearanceRule();
    private Room room;

    @BeforeEach
    void setUp() {
        room = new Room(400, 350, 0);
    }

    @Test
    @DisplayName("A wardrobe inside the swing area is an ERROR naming the wardrobe and the door")
    void fixedFurnitureBlocksDoor() {
        Door door = new Door(100, 0);
        Wardrobe wardrobe = new Wardrobe(100, 20);
        room.addObject(door);
        room.addObject(wardrobe);
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        assertEquals(Severity.ERROR, violations.getFirst().getSeverity());
        assertEquals(List.of(wardrobe.getId(), door.getId()), violations.getFirst().getObjectIds());
    }

    @Test
    @DisplayName("A chair in the swing area is only a WARNING because it is easily moved")
    void chairInSwingIsWarning() {
        room.addObject(new Door(100, 0));
        room.addObject(new Chair(120, 30));
        assertEquals(Severity.WARNING, rule.evaluate(room).getFirst().getSeverity());
    }

    @Test
    @DisplayName("Furniture outside the swing area and outward-opening doors produce nothing")
    void noProblem() {
        room.addObject(new Door(100, 0));
        room.addObject(new Wardrobe(250, 0));
        assertTrue(rule.evaluate(room).isEmpty());

        Room other = new Room(400, 350, 0);
        other.addObject(new Door("d", "Door", 100, 0, 90, 10, 0, false));
        other.addObject(new Wardrobe(100, 20));
        assertTrue(rule.evaluate(other).isEmpty());
    }

    @Test
    @DisplayName("A rotated door on the east wall swings west and is checked in that direction")
    void eastWallDoor() {
        room.addObject(new Door("d", "Door", 390, 100, 90, 10, 90, true));
        room.addObject(new Wardrobe(290, 120));
        assertEquals(1, rule.evaluate(room).size());
    }
}
