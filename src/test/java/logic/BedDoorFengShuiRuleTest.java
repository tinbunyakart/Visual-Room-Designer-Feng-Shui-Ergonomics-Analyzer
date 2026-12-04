package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.Bed;
import model.Door;
import model.Room;
import model.RuleViolation;

/**
 * Tests the Feng Shui bed rule: no "coffin position" (foot pointing at a door) and headboard against a wall.
 */
class BedDoorFengShuiRuleTest {

    private final BedDoorFengShuiRule rule = new BedDoorFengShuiRule();
    private Room room;

    @BeforeEach
    void setUp() {
        room = new Room(400, 350, 0);
        room.addObject(new Door("door", "Door", 100, 340, 90, 10, 180, true));
    }

    @Test
    @DisplayName("Bed whose foot points straight at the south door is in the coffin position")
    void coffinPosition() {
        Bed bed = new Bed(0, 0);
        room.addObject(bed);
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        assertTrue(violations.getFirst().getMessage().contains("coffin"));
        assertEquals(List.of(bed.getId(), "door"), violations.getFirst().getObjectIds());
    }

    @Test
    @DisplayName("Sliding the bed sideways out of line with the door fixes it")
    void notInLine() {
        room.addObject(new Bed(200, 0));
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("A headboard 20 cm from the wall has no backing")
    void headboardAwayFromWall() {
        room.addObject(new Bed(200, 20));
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        assertTrue(violations.getFirst().getMessage().contains("20 cm"));
    }

    @Test
    @DisplayName("A rotated bed (foot west) facing a west-wall door is detected")
    void rotatedBedAndDoor() {
        Room r = new Room(400, 350, 0);
        r.addObject(new Door("d", "Door", 0, 50, 90, 10, 270, true));
        r.addObject(new Bed("b", "Bed", 200, 0, 160, 200, 90, 1000));
        List<RuleViolation> violations = rule.evaluate(r);
        assertEquals(1, violations.size(), "headboard is flush with the east wall, only the coffin issue remains");
        assertTrue(violations.getFirst().getMessage().contains("coffin"));
    }

    @Test
    @DisplayName("Rule belongs to the FENG_SHUI category so it can be toggled off")
    void category() {
        assertEquals(RuleCategory.FENG_SHUI, rule.getCategory());
    }
}
