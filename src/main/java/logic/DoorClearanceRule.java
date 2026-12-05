package logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import model.Door;
import model.Furniture;
import model.Rect;
import model.Room;
import model.RuleViolation;
import model.Severity;

/**
 * Checks that no furniture stands inside the swing area of an inward-opening door.
 * A fixed item blocking a door is an {@link Severity#ERROR} (a safety and usability hazard);
 * an easily movable item such as a chair is a {@link Severity#WARNING}. Flat floor coverings such as
 * rugs do not obstruct the door and are ignored.
 */
public class DoorClearanceRule implements RoomRule {

    /** Display name of this rule. */
    public static final String NAME = "Door clearance";

    /**
     * Creates the rule.
     */
    public DoorClearanceRule() {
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
        return RuleCategory.ERGONOMICS;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<RuleViolation> evaluate(Room room) {
        List<RuleViolation> violations = new ArrayList<>();
        for (Door door : room.getObjectsOfType(Door.class)) {
            Optional<Rect> swing = door.getSwingArea();
            if (swing.isEmpty()) {
                continue;
            }
            for (Furniture item : room.getFurniture()) {
                if (!item.isFloorCovering() && item.getBounds().intersects(swing.get())) {
                    Severity severity = item.isEasilyMovable() ? Severity.WARNING : Severity.ERROR;
                    violations.add(new RuleViolation(NAME, severity,
                            String.format("%s is inside the swing area of %s, so the door cannot open fully.",
                                    RuleText.label(item), RuleText.label(door)),
                            String.format("Keep a clear %s x %s area in front of the door; move %s out of it.",
                                    RuleText.cm(door.getWidth()), RuleText.cm(door.getWidth()), RuleText.label(item)),
                            List.of(item.getId(), door.getId())));
                }
            }
        }
        return violations;
    }
}
