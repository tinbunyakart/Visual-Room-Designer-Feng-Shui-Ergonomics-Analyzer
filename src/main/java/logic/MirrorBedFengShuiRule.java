package logic;

import java.util.ArrayList;
import java.util.List;

import model.Bed;
import model.Mirror;
import model.Room;
import model.RuleViolation;
import model.Severity;

/**
 * Feng Shui mirror placement rule: a mirror should not face a bed directly. Traditional Feng Shui
 * holds that a mirror reflecting the sleeper bounces energy around the bed and disturbs rest.
 *
 * <p>A mirror "faces" a bed when the bed lies beyond the mirror's reflective front edge and the two
 * are in line ({@link Mirror#reflects(model.Rect)}). Mirrors placed beside the bed, or turned to
 * face elsewhere, pass.</p>
 */
public class MirrorBedFengShuiRule implements RoomRule {

    /** Display name of this rule. */
    public static final String NAME = "Feng Shui: mirror placement";

    /**
     * Creates the rule.
     */
    public MirrorBedFengShuiRule() {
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
        List<Bed> beds = room.getObjectsOfType(Bed.class);
        for (Mirror mirror : room.getObjectsOfType(Mirror.class)) {
            for (Bed bed : beds) {
                if (mirror.reflects(bed.getBounds())) {
                    violations.add(new RuleViolation(NAME, Severity.WARNING,
                            String.format("%s faces %s directly, reflecting the sleeper.",
                                    RuleText.label(mirror), RuleText.label(bed)),
                            "Rotate the mirror or move it so its glass does not face the bed.",
                            List.of(mirror.getId(), bed.getId())));
                }
            }
        }
        return violations;
    }
}
