package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.Bed;
import model.Chair;
import model.Desk;
import model.Room;
import model.RuleViolation;
import model.Severity;
import model.Wardrobe;

/**
 * Tests the ergonomic walkway rule: front access clearance and narrow gaps between fixed furniture.
 */
class WalkwayRuleTest {

    private final WalkwayRule rule = new WalkwayRule();
    private Room room;

    @BeforeEach
    void setUp() {
        room = new Room(400, 350, 0);
    }

    @Test
    @DisplayName("Wardrobe facing into an open room has enough clearance")
    void wardrobeWithClearance() {
        room.addObject(new Wardrobe(0, 0));
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("Wardrobe whose doors face the wall gets a WARNING reporting 0 cm available")
    void wardrobeFacingWall() {
        room.addObject(new Wardrobe("w", "Wardrobe", 0, 0, 100, 60, 180, 5000, 60));
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        assertEquals(Severity.WARNING, violations.getFirst().getSeverity());
        assertTrue(violations.getFirst().getMessage().contains("0 cm"));
    }

    @Test
    @DisplayName("A bed inside the wardrobe's door clearance blocks it; reported once, not again as a gap")
    void frontBlocked() {
        Wardrobe wardrobe = new Wardrobe(0, 0);
        Bed bed = new Bed(0, 90);
        room.addObject(wardrobe);
        room.addObject(bed);
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        assertTrue(violations.getFirst().getMessage().contains("blocked"));
        assertEquals(List.of(wardrobe.getId(), bed.getId()), violations.getFirst().getObjectIds());
    }

    @Test
    @DisplayName("A 30 cm gap between two beds is narrower than the 60 cm minimum")
    void narrowGap() {
        room.addObject(new Bed(0, 0));
        room.addObject(new Bed(190, 0));
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        assertTrue(violations.getFirst().getMessage().contains("30 cm"));
    }

    @Test
    @DisplayName("Flush furniture (0 cm) and a comfortable 80 cm gap are both fine")
    void acceptableGaps() {
        room.addObject(new Bed(0, 0));
        room.addObject(new Bed(160, 0));
        assertTrue(rule.evaluate(room).isEmpty());

        Room wide = new Room(400, 350, 0);
        wide.addObject(new Bed(0, 0));
        wide.addObject(new Bed(240, 0));
        assertTrue(rule.evaluate(wide).isEmpty());
    }

    @Test
    @DisplayName("Diagonally offset furniture is not in line, so no gap is measured")
    void diagonalIgnored() {
        room.addObject(new Desk(0, 0));
        room.addObject(new Desk(150, 160));
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("Chairs are easily movable and never count as obstacles")
    void chairsIgnored() {
        room.addObject(new Wardrobe(0, 0));
        room.addObject(new Chair(20, 80));
        room.addObject(new Desk(200, 0));
        room.addObject(new Chair(235, 40));
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("A custom minimum walkway changes the threshold; non-positive values are rejected")
    void customMinimum() {
        room.addObject(new Bed(0, 0));
        room.addObject(new Bed(190, 0));
        assertTrue(new WalkwayRule(25).evaluate(room).isEmpty());
        assertEquals(25, new WalkwayRule(25).getMinWalkway());
        assertThrows(IllegalArgumentException.class, () -> new WalkwayRule(0));
        assertEquals(RuleCategory.ERGONOMICS, rule.getCategory());
    }
}
