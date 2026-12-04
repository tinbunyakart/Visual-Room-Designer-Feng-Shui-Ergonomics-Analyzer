package logic;

import java.util.List;

import model.Room;
import model.RuleViolation;

/**
 * A single layout check (Strategy pattern). {@link RoomAnalyzer} holds a list of rules and
 * evaluates them polymorphically, so a new check is added by writing one new class without
 * changing the analyzer.
 */
public interface RoomRule {

    /**
     * Returns the human-readable rule name shown next to its violations.
     *
     * @return the rule name
     */
    String getName();

    /**
     * Returns the category used to enable or disable the rule.
     *
     * @return the rule category
     */
    RuleCategory getCategory();

    /**
     * Checks the room and reports every problem found. Must not modify the room.
     *
     * @param room the room to check
     * @return the violations found; an empty list if the room passes
     */
    List<RuleViolation> evaluate(Room room);
}
