package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.Bed;
import model.Desk;
import model.Room;
import model.RuleViolation;
import model.Severity;

/**
 * Tests that {@link CollisionRule} turns collisions into ERROR violations that name both objects.
 */
class CollisionRuleTest {

    private final CollisionRule rule = new CollisionRule();

    @Test
    @DisplayName("Each overlapping pair becomes one ERROR listing both object ids")
    void overlapIsError() {
        Room room = new Room(400, 350, 0);
        Bed bed = new Bed(0, 0);
        Desk desk = new Desk(100, 100);
        room.addObject(bed);
        room.addObject(desk);
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        assertEquals(Severity.ERROR, violations.getFirst().getSeverity());
        assertEquals(List.of(bed.getId(), desk.getId()), violations.getFirst().getObjectIds());
    }

    @Test
    @DisplayName("A room without overlaps produces no violations; category is GENERAL")
    void cleanRoom() {
        Room room = new Room(400, 350, 0);
        room.addObject(new Bed(0, 0));
        assertTrue(rule.evaluate(room).isEmpty());
        assertEquals(RuleCategory.GENERAL, rule.getCategory());
    }
}
