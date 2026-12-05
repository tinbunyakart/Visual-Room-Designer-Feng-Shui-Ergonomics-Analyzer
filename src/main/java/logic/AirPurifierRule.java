package logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import model.AirPurifier;
import model.Direction;
import model.Furniture;
import model.Rect;
import model.Room;
import model.RuleViolation;
import model.Severity;

/**
 * Ergonomics rule for air purifiers.
 * <ul>
 *   <li><b>Intake clearance (WARNING):</b> a purifier pressed against a wall, or with other
 *       furniture right next to it, cannot draw in enough air. Every side needs at least
 *       {@link AirPurifier#MIN_INTAKE_CLEARANCE} of free space. Flat floor coverings such as rugs do
 *       not block the intakes.</li>
 *   <li><b>Coverage (INFO):</b> if the combined filtration area of all purifiers
 *       ({@code pi * r^2} each) is smaller than the room's floor area, part of the room is not
 *       cleaned effectively.</li>
 * </ul>
 */
public class AirPurifierRule implements RoomRule {

    /** Display name of this rule. */
    public static final String NAME = "Air purifier placement";

    /**
     * Creates the rule.
     */
    public AirPurifierRule() {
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
        List<AirPurifier> purifiers = room.getObjectsOfType(AirPurifier.class);
        for (AirPurifier purifier : purifiers) {
            checkWallClearance(room, purifier, violations);
            checkBlockingFurniture(room, purifier, violations);
        }
        checkCoverage(room, purifiers, violations);
        return violations;
    }

    private static void checkWallClearance(Room room, AirPurifier purifier, List<RuleViolation> violations) {
        double closest = Double.MAX_VALUE;
        for (Direction side : Direction.values()) {
            closest = Math.min(closest, room.distanceToWall(purifier.getBounds(), side));
        }
        if (closest < AirPurifier.MIN_INTAKE_CLEARANCE - Rect.EPSILON) {
            violations.add(new RuleViolation(NAME, Severity.WARNING,
                    String.format("%s is only %s from a wall; its air intake needs at least %s.",
                            RuleText.label(purifier), RuleText.cm(Math.max(0, closest)),
                            RuleText.cm(AirPurifier.MIN_INTAKE_CLEARANCE)),
                    "Pull the purifier away from the wall so air can flow into it freely.",
                    List.of(purifier.getId())));
        }
    }

    private static void checkBlockingFurniture(Room room, AirPurifier purifier, List<RuleViolation> violations) {
        Rect intake = purifier.getIntakeZone();
        for (Furniture other : room.getFurniture()) {
            if (other == purifier || other.isFloorCovering() || !other.getBounds().intersects(intake)) {
                continue;
            }
            violations.add(new RuleViolation(NAME, Severity.WARNING,
                    String.format("%s is within %s of %s and blocks its air intake.",
                            RuleText.label(other), RuleText.cm(AirPurifier.MIN_INTAKE_CLEARANCE),
                            RuleText.label(purifier)),
                    "Leave a small gap around the purifier so it can draw in air.",
                    List.of(purifier.getId(), other.getId())));
        }
    }

    private static void checkCoverage(Room room, List<AirPurifier> purifiers, List<RuleViolation> violations) {
        if (purifiers.isEmpty()) {
            return;
        }
        double covered = purifiers.stream().mapToDouble(AirPurifier::getCoverageArea).sum();
        double floor = RoomMetrics.floorArea(room);
        if (covered + Rect.EPSILON < floor) {
            violations.add(new RuleViolation(NAME, Severity.INFO,
                    String.format(Locale.ROOT,
                            "The air purifier coverage (%.1f m²) only reaches about %.0f%% of the %.1f m² floor.",
                            covered / RoomMetrics.CM2_PER_M2, 100.0 * covered / floor,
                            floor / RoomMetrics.CM2_PER_M2),
                    "Choose a purifier with a larger coverage radius, or add a second one.",
                    purifiers.stream().map(AirPurifier::getId).toList()));
        }
    }
}
