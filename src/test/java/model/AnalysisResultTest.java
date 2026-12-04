package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests the immutable result types {@link RuleViolation} and {@link AnalysisResult}.
 */
class AnalysisResultTest {

    private static RuleViolation violation(Severity severity) {
        return new RuleViolation("Rule", severity, "Problem", "Fix it", List.of("id-1"));
    }

    @Test
    @DisplayName("RuleViolation stores all fields and rejects blank or null input")
    void violationValidation() {
        RuleViolation v = violation(Severity.WARNING);
        assertEquals("Rule", v.getRuleName());
        assertEquals("Fix it", v.getRecommendation());
        assertTrue(v.involves("id-1"));
        assertFalse(v.involves("id-2"));
        assertTrue(v.toString().contains("WARNING"));
        assertThrows(IllegalArgumentException.class, () -> new RuleViolation("R", Severity.INFO, " ", "x", List.of()));
        assertThrows(NullPointerException.class, () -> new RuleViolation("R", null, "m", "x", List.of()));
    }

    @Test
    @DisplayName("RuleViolation copies the id list so later changes do not leak in")
    void violationDefensiveCopy() {
        List<String> ids = new ArrayList<>(List.of("a"));
        RuleViolation v = new RuleViolation("R", Severity.INFO, "m", "r", ids);
        ids.add("b");
        assertEquals(List.of("a"), v.getObjectIds());
        assertThrows(UnsupportedOperationException.class, () -> v.getObjectIds().add("c"));
    }

    @Test
    @DisplayName("Severity penalties increase from INFO to ERROR")
    void severityPenalties() {
        assertEquals(0, Severity.INFO.getPenalty());
        assertTrue(Severity.WARNING.getPenalty() < Severity.ERROR.getPenalty());
    }

    @Test
    @DisplayName("AnalysisResult counts and filters by severity and reports budget figures")
    void resultQueries() {
        AnalysisResult result = new AnalysisResult(65,
                List.of(violation(Severity.WARNING), violation(Severity.ERROR), violation(Severity.WARNING)),
                12000, 10000, true);
        assertEquals(65, result.getScore());
        assertEquals(2, result.countBySeverity(Severity.WARNING));
        assertEquals(1, result.getViolations(Severity.ERROR).size());
        assertTrue(result.hasErrors());
        assertEquals(-2000, result.getRemainingBudget());
        assertTrue(result.isFengShuiEnabled());
        assertThrows(UnsupportedOperationException.class, () -> result.getViolations().clear());
    }

    @Test
    @DisplayName("Scores outside 0..100 are rejected")
    void scoreRange() {
        assertThrows(IllegalArgumentException.class, () -> new AnalysisResult(101, List.of(), 0, 0, false));
        assertThrows(IllegalArgumentException.class, () -> new AnalysisResult(-1, List.of(), 0, 0, false));
        assertFalse(new AnalysisResult(100, List.of(), 0, 0, false).hasErrors());
    }
}
