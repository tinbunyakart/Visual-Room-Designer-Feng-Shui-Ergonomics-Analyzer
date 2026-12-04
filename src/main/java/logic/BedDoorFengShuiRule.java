package logic;

import java.util.ArrayList;
import java.util.List;

import model.Bed;
import model.Door;
import model.Room;
import model.RuleViolation;
import model.Severity;

/**
 * Feng Shui bed placement rule:
 * <ul>
 *   <li>The foot of the bed must not point straight at a door (the "coffin position").</li>
 *   <li>The headboard should rest against a solid wall for support.</li>
 * </ul>
 */
public class BedDoorFengShuiRule implements RoomRule {

    /** Display name of this rule. */
    public static final String NAME = "Feng Shui: bed placement";
    /** Maximum gap (cm) between headboard and wall that still counts as "against the wall". */
    public static final double HEADBOARD_WALL_TOLERANCE = 5.0;

    /**
     * Creates the rule.
     */
    public BedDoorFengShuiRule() {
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
        return RuleCategory.FENG_SHUI;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<RuleViolation> evaluate(Room room) {
        List<RuleViolation> violations = new ArrayList<>();
        List<Door> doors = room.getObjectsOfType(Door.class);
        for (Bed bed : room.getObjectsOfType(Bed.class)) {
            for (Door door : doors) {
                if (bed.getFootDirection().isAhead(bed.getBounds(), door.getBounds())) {
                    violations.add(new RuleViolation(NAME, Severity.WARNING,
                            String.format("The foot of %s points directly at %s (the 'coffin position').",
                                    RuleText.label(bed), RuleText.label(door)),
                            "Rotate the bed or slide it sideways so its foot is not in line with the door.",
                            List.of(bed.getId(), door.getId())));
                }
            }
            double gap = room.distanceToWall(bed.getBounds(), bed.getHeadboardDirection());
            if (gap > HEADBOARD_WALL_TOLERANCE) {
                violations.add(new RuleViolation(NAME, Severity.WARNING,
                        String.format("The headboard of %s is %s away from the wall, so it has no solid backing.",
                                RuleText.label(bed), RuleText.cm(gap)),
                        "Push the headboard flat against a solid wall.",
                        List.of(bed.getId())));
            }
        }
        return violations;
    }
}
