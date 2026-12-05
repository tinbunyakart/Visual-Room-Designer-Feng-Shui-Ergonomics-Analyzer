package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.Bed;
import model.Door;
import model.Room;
import model.RuleViolation;
import model.Severity;
import model.ShoeRack;

/**
 * Tests the shoe rack rule: hygiene distance from beds and proximity to the entrance door.
 */
class ShoeRackPlacementRuleTest {

    private final ShoeRackPlacementRule rule = new ShoeRackPlacementRule();
    private final Room room = new Room(400, 350, 0);

    @Test
    @DisplayName("A rack near the door and away from the bed passes")
    void wellPlaced() {
        room.addObject(new Door(300, 0));
        room.addObject(new ShoeRack(300, 100));
        room.addObject(new Bed(0, 150));
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("A rack right next to a bed is unhygienic (WARNING naming both)")
    void nextToBed() {
        Bed bed = new Bed(0, 0);
        ShoeRack rack = new ShoeRack(180, 0);
        room.addObject(bed);
        room.addObject(rack);
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        assertEquals(Severity.WARNING, violations.getFirst().getSeverity());
        assertEquals(List.of(rack.getId(), bed.getId()), violations.getFirst().getObjectIds());
    }

    @Test
    @DisplayName("A rack far from the only door is flagged (WARNING naming the door)")
    void farFromDoor() {
        Door door = new Door(300, 0);
        ShoeRack rack = new ShoeRack(0, 320);
        room.addObject(door);
        room.addObject(rack);
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        assertTrue(violations.getFirst().getMessage().contains("door"));
        assertEquals(List.of(rack.getId(), door.getId()), violations.getFirst().getObjectIds());
    }

    @Test
    @DisplayName("The nearest of several doors decides the distance check")
    void nearestDoor() {
        room.addObject(new Door(300, 0));
        room.addObject(new Door("d2", "Balcony door", 0, 340, 90, 10, 180, true));
        room.addObject(new ShoeRack(0, 250));
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("Without a door, only the bed distance is checked")
    void noDoor() {
        room.addObject(new ShoeRack(0, 320));
        assertTrue(rule.evaluate(room).isEmpty());
    }
}
