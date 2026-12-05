package logic;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import model.Furniture;
import model.Rect;
import model.Room;
import model.RuleViolation;
import model.Severity;

/**
 * Ergonomic walkway check. It reports two kinds of problems:
 * <ol>
 *   <li><b>Blocked access:</b> furniture that needs space in front of it
 *       ({@link Furniture#getRequiredFrontClearance()}, for example wardrobe doors or desk seating)
 *       but faces a wall too closely or has another fixed item inside that space.</li>
 *   <li><b>Narrow passage:</b> two fixed items in line with each other separated by a gap that is
 *       wider than 0 but narrower than the minimum walkway (default 60 cm, the common
 *       ergonomic minimum for a one-person passage).</li>
 * </ol>
 * Easily movable furniture such as chairs, and walkable floor coverings such as rugs, are ignored
 * as obstacles.
 */
public class WalkwayRule implements RoomRule {

    /** Display name of this rule. */
    public static final String NAME = "Walkway clearance";
    /** Ergonomic minimum width of a walkway between furniture (cm). */
    public static final double DEFAULT_MIN_WALKWAY = 60.0;

    private final double minWalkway;

    /**
     * Creates the rule with the default 60 cm minimum walkway.
     */
    public WalkwayRule() {
        this(DEFAULT_MIN_WALKWAY);
    }

    /**
     * Creates the rule with a custom minimum walkway.
     *
     * @param minWalkway minimum walkway width in cm, positive
     * @throws IllegalArgumentException if {@code minWalkway} is not positive
     */
    public WalkwayRule(double minWalkway) {
        if (!Double.isFinite(minWalkway) || minWalkway <= 0) {
            throw new IllegalArgumentException("minWalkway must be positive: " + minWalkway);
        }
        this.minWalkway = minWalkway;
    }

    /**
     * Returns the minimum walkway width.
     *
     * @return the width in cm
     */
    public double getMinWalkway() {
        return minWalkway;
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
        List<Furniture> fixed = room.getFurniture().stream()
                .filter(f -> !f.isEasilyMovable() && !f.isFloorCovering())
                .toList();
        List<RuleViolation> violations = new ArrayList<>();
        Set<String> reportedPairs = new HashSet<>();

        for (Furniture item : fixed) {
            checkFrontAccess(room, item, fixed, violations, reportedPairs);
        }
        for (int i = 0; i < fixed.size(); i++) {
            for (int j = i + 1; j < fixed.size(); j++) {
                checkGap(fixed.get(i), fixed.get(j), violations, reportedPairs);
            }
        }
        return violations;
    }

    private void checkFrontAccess(Room room, Furniture item, List<Furniture> fixed,
                                  List<RuleViolation> violations, Set<String> reportedPairs) {
        double required = item.getRequiredFrontClearance();
        if (required <= 0) {
            return;
        }
        Rect zone = item.getFacing().adjacentZone(item.getBounds(), required);
        if (!room.isInside(zone)) {
            double available = Math.max(0, room.distanceToWall(item.getBounds(), item.getFacing()));
            violations.add(new RuleViolation(NAME, Severity.WARNING,
                    String.format("%s has only %s of space in front of it before the wall; it needs %s.",
                            RuleText.label(item), RuleText.cm(available), RuleText.cm(required)),
                    "Move it away from the wall or rotate it so its front faces into the room.",
                    List.of(item.getId())));
            return;
        }
        for (Furniture other : fixed) {
            if (other != item && !CollisionDetector.mayOverlap(item, other) && zone.intersects(other.getBounds())) {
                reportedPairs.add(pairKey(item, other));
                violations.add(new RuleViolation(NAME, Severity.WARNING,
                        String.format("The front of %s is blocked by %s; it needs %s of clear space.",
                                RuleText.label(item), RuleText.label(other), RuleText.cm(required)),
                        String.format("Move %s at least %s away from the front of %s.",
                                RuleText.label(other), RuleText.cm(required), RuleText.label(item)),
                        List.of(item.getId(), other.getId())));
            }
        }
    }

    private void checkGap(Furniture a, Furniture b, List<RuleViolation> violations, Set<String> reportedPairs) {
        if (reportedPairs.contains(pairKey(a, b)) || CollisionDetector.mayOverlap(a, b)) {
            return;
        }
        Rect ra = a.getBounds();
        Rect rb = b.getBounds();
        double gap;
        if (ra.overlapsHorizontally(rb)) {
            gap = ra.verticalGap(rb);
        } else if (ra.overlapsVertically(rb)) {
            gap = ra.horizontalGap(rb);
        } else {
            return;
        }
        if (gap > Rect.EPSILON && gap < minWalkway - Rect.EPSILON) {
            violations.add(new RuleViolation(NAME, Severity.WARNING,
                    String.format("The %s gap between %s and %s is narrower than the %s minimum walkway.",
                            RuleText.cm(gap), RuleText.label(a), RuleText.label(b), RuleText.cm(minWalkway)),
                    String.format("Widen the gap to at least %s, or push them together to remove the unusable space.",
                            RuleText.cm(minWalkway)),
                    List.of(a.getId(), b.getId())));
        }
    }

    private static String pairKey(Furniture a, Furniture b) {
        return a.getId().compareTo(b.getId()) < 0 ? a.getId() + "|" + b.getId() : b.getId() + "|" + a.getId();
    }
}
