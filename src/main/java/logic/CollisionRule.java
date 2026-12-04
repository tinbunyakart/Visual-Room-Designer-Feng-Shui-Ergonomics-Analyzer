package logic;

import java.util.ArrayList;
import java.util.List;

import model.Room;
import model.RoomObject;
import model.RuleViolation;
import model.Severity;

/**
 * Reports overlapping objects and objects outside the walls as errors, using {@link CollisionDetector}.
 */
public class CollisionRule implements RoomRule {

    /** Display name of this rule. */
    public static final String NAME = "Collision";

    /**
     * Creates the rule.
     */
    public CollisionRule() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getName() {
        return NAME;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public RuleCategory getCategory() {
        return RuleCategory.GENERAL;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<RuleViolation> evaluate(Room room) {
        List<RuleViolation> violations = new ArrayList<>();
        for (CollisionDetector.Collision c : CollisionDetector.findAllCollisions(room)) {
            violations.add(new RuleViolation(NAME, Severity.ERROR,
                    String.format("%s overlaps %s.", RuleText.label(c.first()), RuleText.label(c.second())),
                    String.format("Move %s or %s so their footprints no longer overlap.",
                            RuleText.label(c.first()), RuleText.label(c.second())),
                    List.of(c.first().getId(), c.second().getId())));
        }
        for (RoomObject o : CollisionDetector.findOutOfBounds(room)) {
            violations.add(new RuleViolation(NAME, Severity.ERROR,
                    String.format("%s extends outside the room.", RuleText.label(o)),
                    "Move it completely inside the walls.",
                    List.of(o.getId())));
        }
        return violations;
    }
}
