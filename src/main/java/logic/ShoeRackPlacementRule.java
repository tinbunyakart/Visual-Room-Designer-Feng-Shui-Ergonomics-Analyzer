package logic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import model.Bed;
import model.Door;
import model.Room;
import model.RuleViolation;
import model.Severity;
import model.ShoeRack;

/**
 * Ergonomics and hygiene rule for shoe racks.
 * <ul>
 *   <li><b>Near a bed (WARNING):</b> shoes carry outdoor dirt and odor, so a rack less than
 *       {@link #MIN_BED_DISTANCE} from a bed is unhygienic.</li>
 *   <li><b>Far from the door (WARNING):</b> when the room has a door, the rack should be within
 *       {@link #MAX_DOOR_DISTANCE} of the nearest one so shoes come off at the entrance instead of
 *       being carried across the floor.</li>
 * </ul>
 * Distances are measured edge to edge.
 */
public class ShoeRackPlacementRule implements RoomRule {

    /** Display name of this rule. */
    public static final String NAME = "Shoe rack placement";
    /** Minimum distance between a shoe rack and any bed (cm). */
    public static final double MIN_BED_DISTANCE = 50;
    /** Maximum distance between a shoe rack and the nearest door (cm). */
    public static final double MAX_DOOR_DISTANCE = 150;

    /**
     * Creates the rule.
     */
    public ShoeRackPlacementRule() {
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
        List<Bed> beds = room.getObjectsOfType(Bed.class);
        List<Door> doors = room.getObjectsOfType(Door.class);
        for (ShoeRack rack : room.getObjectsOfType(ShoeRack.class)) {
            for (Bed bed : beds) {
                double gap = rack.getBounds().distanceTo(bed.getBounds());
                if (gap < MIN_BED_DISTANCE) {
                    violations.add(new RuleViolation(NAME, Severity.WARNING,
                            String.format("%s is only %s from %s; outdoor dirt from shoes ends up near where you sleep.",
                                    RuleText.label(rack), RuleText.cm(gap), RuleText.label(bed)),
                            String.format("Keep the shoe rack at least %s away from the bed, ideally by the door.",
                                    RuleText.cm(MIN_BED_DISTANCE)),
                            List.of(rack.getId(), bed.getId())));
                }
            }
            Optional<Door> nearest = doors.stream()
                    .min(Comparator.comparingDouble(d -> rack.getBounds().distanceTo(d.getBounds())));
            if (nearest.isPresent()) {
                double gap = rack.getBounds().distanceTo(nearest.get().getBounds());
                if (gap > MAX_DOOR_DISTANCE) {
                    violations.add(new RuleViolation(NAME, Severity.WARNING,
                            String.format("%s is %s from the nearest door (%s), so shoes are carried across the room.",
                                    RuleText.label(rack), RuleText.cm(gap), RuleText.label(nearest.get())),
                            String.format("Move the shoe rack within %s of the entrance.",
                                    RuleText.cm(MAX_DOOR_DISTANCE)),
                            List.of(rack.getId(), nearest.get().getId())));
                }
            }
        }
        return violations;
    }
}
