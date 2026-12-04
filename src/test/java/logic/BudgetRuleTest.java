package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

/**
 * Tests the budget rule thresholds: under 90 % is fine, 90-100 % is INFO, over 100 % is ERROR.
 */
class BudgetRuleTest {

    private final BudgetRule rule = new BudgetRule();
    private Room room;
    private Bed bed;

    @BeforeEach
    void setUp() {
        room = new Room(400, 350, 10000);
        bed = new Bed(0, 0);
        room.addObject(bed);
    }

    @Test
    @DisplayName("80 % of the budget used: no violation")
    void underBudget() {
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("95 % of the budget used: INFO near-limit notice")
    void nearLimit() {
        room.addObject(new Chair(200, 0));
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        assertEquals(Severity.INFO, violations.getFirst().getSeverity());
    }

    @Test
    @DisplayName("Exactly at the budget is not over budget")
    void exactlyAtBudget() {
        bed.setPrice(10000);
        assertEquals(Severity.INFO, rule.evaluate(room).getFirst().getSeverity());
    }

    @Test
    @DisplayName("Over budget: ERROR stating the overspend and naming the most expensive item")
    void overBudget() {
        room.addObject(new Desk(200, 0));
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        RuleViolation v = violations.getFirst();
        assertEquals(Severity.ERROR, v.getSeverity());
        assertTrue(v.getMessage().contains("1,500.00"));
        assertEquals(List.of(bed.getId()), v.getObjectIds());
    }

    @Test
    @DisplayName("A budget of 0 means no budget, so the rule is skipped")
    void noBudget() {
        room.setBudget(0);
        room.addObject(new Desk(200, 0));
        assertTrue(rule.evaluate(room).isEmpty());
    }
}
