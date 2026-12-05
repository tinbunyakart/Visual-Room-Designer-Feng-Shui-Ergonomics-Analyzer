package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.AirPurifier;
import model.Plant;
import model.Room;
import model.Rug;
import model.RuleViolation;
import model.Severity;

/**
 * Tests the air purifier rule: intake clearance from walls and furniture (WARNING) and whether the
 * combined coverage area reaches the whole floor (INFO).
 */
class AirPurifierRuleTest {

    private final AirPurifierRule rule = new AirPurifierRule();
    private final Room room = new Room(400, 350, 0);

    @Test
    @DisplayName("A free-standing purifier whose coverage spans the room passes")
    void wellPlaced() {
        room.addObject(new AirPurifier(180, 150));
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("A purifier pushed against a wall has blocked intakes (WARNING)")
    void againstWall() {
        AirPurifier purifier = new AirPurifier(0, 150);
        room.addObject(purifier);
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        assertEquals(Severity.WARNING, violations.getFirst().getSeverity());
        assertTrue(violations.getFirst().getMessage().contains("wall"));
        assertEquals(List.of(purifier.getId()), violations.getFirst().getObjectIds());
    }

    @Test
    @DisplayName("Exactly the minimum clearance from the wall is accepted")
    void exactWallClearance() {
        room.addObject(new AirPurifier(AirPurifier.MIN_INTAKE_CLEARANCE, 150));
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("Furniture right next to the purifier blocks its intake (WARNING naming both)")
    void blockedByFurniture() {
        AirPurifier purifier = new AirPurifier(180, 150);
        Plant plant = new Plant(225, 150);
        room.addObject(purifier);
        room.addObject(plant);
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        assertEquals(List.of(purifier.getId(), plant.getId()), violations.getFirst().getObjectIds());
    }

    @Test
    @DisplayName("A rug under the purifier does not block the intake")
    void rugDoesNotBlock() {
        room.addObject(new Rug(100, 100));
        room.addObject(new AirPurifier(180, 150));
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("A purifier too small for a large room gives an INFO about coverage")
    void coverageTooSmall() {
        Room large = new Room(800, 600, 0);
        large.addObject(new AirPurifier(380, 280));
        List<RuleViolation> violations = rule.evaluate(large);
        assertEquals(1, violations.size());
        assertEquals(Severity.INFO, violations.getFirst().getSeverity());
        assertTrue(violations.getFirst().getMessage().contains("coverage"));
    }

    @Test
    @DisplayName("A larger coverage radius, or no purifier at all, gives no coverage message")
    void coverageEnoughOrAbsent() {
        Room large = new Room(800, 600, 0);
        assertTrue(rule.evaluate(large).isEmpty());
        large.addObject(new AirPurifier("p", "Big purifier", 380, 280, 40, 40, 0, 9000, 400));
        assertTrue(rule.evaluate(large).isEmpty());
    }
}
