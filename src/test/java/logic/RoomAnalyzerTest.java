package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.AnalysisResult;
import model.Bed;
import model.Door;
import model.Room;
import model.RuleViolation;
import model.Severity;

/**
 * Tests polymorphic rule evaluation, scoring and the Feng Shui toggle.
 */
class RoomAnalyzerTest {

    /** Test double: a rule that always reports the given severities. */
    private static final class FixedRule implements RoomRule {
        private final RuleCategory category;
        private final List<Severity> severities;
        private int calls;

        FixedRule(RuleCategory category, Severity... severities) {
            this.category = category;
            this.severities = List.of(severities);
        }

        @Override
        public String getName() {
            return "Fixed " + category;
        }

        @Override
        public RuleCategory getCategory() {
            return category;
        }

        @Override
        public List<RuleViolation> evaluate(Room room) {
            calls++;
            return severities.stream()
                    .map(s -> new RuleViolation(getName(), s, "problem", "fix", List.of()))
                    .toList();
        }
    }

    private final Room room = new Room(400, 350, 0);

    @Test
    @DisplayName("An empty room scores 100 with the default rules")
    void emptyRoomPerfect() {
        AnalysisResult result = new RoomAnalyzer().analyze(room);
        assertEquals(100, result.getScore());
        assertTrue(result.getViolations().isEmpty());
    }

    @Test
    @DisplayName("Default rule set contains all nine rules, including the mirror, air purifier and shoe rack rules")
    void defaultRules() {
        assertEquals(9, RoomAnalyzer.createDefaultRules().size());
        assertEquals(9, new RoomAnalyzer().getRules().size());
        assertTrue(RoomAnalyzer.createDefaultRules().stream().anyMatch(r -> r instanceof AirPurifierRule));
        assertTrue(RoomAnalyzer.createDefaultRules().stream().anyMatch(r -> r instanceof ShoeRackPlacementRule));
        assertTrue(RoomAnalyzer.createDefaultRules().stream().anyMatch(r -> r instanceof MirrorBedFengShuiRule));
    }

    @Test
    @DisplayName("Every rule is called through the RoomRule interface and its violations are collected")
    void polymorphicEvaluation() {
        FixedRule a = new FixedRule(RuleCategory.ERGONOMICS, Severity.WARNING);
        FixedRule b = new FixedRule(RuleCategory.GENERAL, Severity.ERROR, Severity.INFO);
        AnalysisResult result = new RoomAnalyzer(List.of(a, b)).analyze(room);
        assertEquals(1, a.calls);
        assertEquals(1, b.calls);
        assertEquals(3, result.getViolations().size());
        assertEquals(100 - 10 - 25 - 0, result.getScore());
    }

    @Test
    @DisplayName("The score never drops below 0")
    void scoreClampedAtZero() {
        FixedRule many = new FixedRule(RuleCategory.GENERAL,
                Severity.ERROR, Severity.ERROR, Severity.ERROR, Severity.ERROR, Severity.ERROR);
        assertEquals(0, new RoomAnalyzer(List.of(many)).analyze(room).getScore());
    }

    @Test
    @DisplayName("Turning Feng Shui off skips FENG_SHUI rules but keeps all others")
    void fengShuiToggle() {
        FixedRule fengShui = new FixedRule(RuleCategory.FENG_SHUI, Severity.WARNING);
        FixedRule ergonomic = new FixedRule(RuleCategory.ERGONOMICS, Severity.WARNING);
        RoomAnalyzer analyzer = new RoomAnalyzer(List.of(fengShui, ergonomic));
        assertTrue(analyzer.isFengShuiEnabled());
        assertEquals(80, analyzer.analyze(room).getScore());

        analyzer.setFengShuiEnabled(false);
        AnalysisResult result = analyzer.analyze(room);
        assertEquals(90, result.getScore());
        assertFalse(result.isFengShuiEnabled());
        assertEquals(1, fengShui.calls, "disabled rule must not be evaluated");
        assertEquals(List.of(ergonomic), analyzer.getActiveRules());

        analyzer.setFengShuiEnabled(true);
        assertEquals(80, analyzer.analyze(room).getScore());
    }

    @Test
    @DisplayName("End to end: a coffin-position bed costs 10 points only while Feng Shui is on")
    void realRoomFengShui() {
        room.addObject(new Door("d", "Door", 100, 340, 90, 10, 180, true));
        room.addObject(new Bed(0, 0));
        RoomAnalyzer analyzer = new RoomAnalyzer();
        assertEquals(90, analyzer.analyze(room).getScore());
        analyzer.setFengShuiEnabled(false);
        assertEquals(100, analyzer.analyze(room).getScore());
    }

    @Test
    @DisplayName("Rules can be added and removed; null rules and rooms are rejected")
    void ruleManagement() {
        RoomAnalyzer analyzer = new RoomAnalyzer(List.of());
        FixedRule rule = new FixedRule(RuleCategory.GENERAL, Severity.ERROR);
        analyzer.addRule(rule);
        assertEquals(75, analyzer.analyze(room).getScore());
        assertTrue(analyzer.removeRule(rule));
        assertEquals(100, analyzer.analyze(room).getScore());
        assertThrows(NullPointerException.class, () -> analyzer.addRule(null));
        assertThrows(NullPointerException.class, () -> analyzer.analyze(null));
        assertThrows(UnsupportedOperationException.class, () -> analyzer.getRules().clear());
    }

    @Test
    @DisplayName("Result carries total cost and budget")
    void resultCarriesBudget() {
        Room priced = new Room(400, 350, 20000);
        priced.addObject(new Bed(0, 0));
        AnalysisResult result = new RoomAnalyzer().analyze(priced);
        assertEquals(Bed.DEFAULT_PRICE, result.getTotalCost());
        assertEquals(20000, result.getBudget());
    }
}
