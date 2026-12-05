package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.Bed;
import model.Mirror;
import model.Room;
import model.RuleViolation;
import model.Severity;
import model.VanityTable;

/**
 * Tests the Feng Shui rule that a mirror must not face a bed, and that the analyzer applies it only in
 * Feng Shui mode.
 */
class MirrorBedFengShuiRuleTest {

    private final MirrorBedFengShuiRule rule = new MirrorBedFengShuiRule();
    private final Room room = new Room(400, 400, 0);

    @Test
    @DisplayName("A mirror whose glass faces the bed is a warning naming both objects")
    void mirrorFacingBed() {
        Bed bed = new Bed(100, 200);
        Mirror mirror = new Mirror(150, 0);
        room.addObject(bed);
        room.addObject(mirror);
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        RuleViolation v = violations.get(0);
        assertEquals(Severity.WARNING, v.getSeverity());
        assertEquals(List.of(mirror.getId(), bed.getId()), v.getObjectIds());
    }

    @Test
    @DisplayName("A mirror beside the bed (not in line) passes")
    void mirrorBesideBed() {
        room.addObject(new Bed(0, 200));
        room.addObject(new Mirror(300, 0));
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("Rotating the mirror away from the bed fixes the violation")
    void mirrorTurnedAway() {
        room.addObject(new Bed(100, 200));
        Mirror mirror = new Mirror(150, 20);
        room.addObject(mirror);
        assertEquals(1, rule.evaluate(room).size());
        assertTrue(room.rotateObject(mirror.getId(), 90));
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("A mirror past the foot of the bed with its glass facing away from the bed passes")
    void mirrorFacingAway() {
        room.addObject(new Bed(100, 0));
        room.addObject(new Mirror(150, 300));
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("Rooms without mirrors or beds pass")
    void nothingToCheck() {
        assertTrue(rule.evaluate(room).isEmpty());
        room.addObject(new Mirror(0, 0));
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("The rule is a Feng Shui rule and is skipped by the analyzer when Feng Shui mode is off")
    void analyzerToggle() {
        assertEquals(RuleCategory.FENG_SHUI, rule.getCategory());
        room.addObject(new Bed(100, 200));
        room.addObject(new Mirror(150, 0));
        RoomAnalyzer analyzer = new RoomAnalyzer(List.of(rule));
        assertEquals(1, analyzer.analyze(room).getViolations().size());
        analyzer.setFengShuiEnabled(false);
        assertTrue(analyzer.analyze(room).getViolations().isEmpty());
    }

    @Test
    @DisplayName("A vanity table whose built-in mirror faces the bed is flagged polymorphically via Reflective")
    void vanityFacingBed() {
        Bed bed = new Bed(100, 200);
        VanityTable vanity = new VanityTable(130, 0);
        room.addObject(bed);
        room.addObject(vanity);
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        assertEquals(Severity.WARNING, violations.get(0).getSeverity());
        assertEquals(List.of(vanity.getId(), bed.getId()), violations.get(0).getObjectIds());
        assertTrue(violations.get(0).getMessage().contains(VanityTable.TYPE_NAME));
    }

    @Test
    @DisplayName("A mirror and a vanity table both facing the bed give one warning each")
    void mirrorAndVanityFacingBed() {
        room.addObject(new Bed(100, 200));
        room.addObject(new Mirror(110, 0));
        room.addObject(new VanityTable(170, 0));
        assertEquals(2, rule.evaluate(room).size());
    }

    @Test
    @DisplayName("A vanity table turned away from the bed passes, and Feng Shui mode off silences it")
    void vanityTurnedAwayOrModeOff() {
        room.addObject(new Bed(100, 200));
        VanityTable vanity = new VanityTable(130, 0);
        room.addObject(vanity);
        RoomAnalyzer analyzer = new RoomAnalyzer(List.of(rule));
        analyzer.setFengShuiEnabled(false);
        assertTrue(analyzer.analyze(room).getViolations().isEmpty());
        assertTrue(room.rotateObject(vanity.getId(), 180));
        assertTrue(rule.evaluate(room).isEmpty());
    }
}
