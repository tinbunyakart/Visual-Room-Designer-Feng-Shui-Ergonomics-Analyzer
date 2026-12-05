package logic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import model.Desk;
import model.FloorLamp;
import model.Direction;
import model.LightSource;
import model.Room;
import model.RuleViolation;
import model.Severity;
import model.Window;

/**
 * Ergonomic desk lighting rule. A desk should be inside the daylight zone of a window, and
 * that window should be to the user's side:
 * <ul>
 *   <li>Window <b>behind</b> the user: glare and reflections on the screen, shadow on the desk.</li>
 *   <li>Window <b>in front of</b> the user: backlighting, so the bright window behind the
 *       screen causes eye strain.</li>
 *   <li>No window in range: insufficient light, <em>unless</em> an artificial
 *       {@link LightSource} such as a {@link FloorLamp} illuminates the desk instead.</li>
 * </ul>
 * When several windows light the desk, the closest one decides the orientation check. Lamps are
 * found polymorphically through the {@code LightSource} interface, so any future artificial light
 * source is honored without changing this rule.
 */
public class DeskLightingRule implements RoomRule {

    /** Display name of this rule. */
    public static final String NAME = "Desk lighting";

    /**
     * Creates the rule.
     */
    public DeskLightingRule() {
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
        List<Window> windows = room.getObjectsOfType(Window.class);
        List<LightSource> artificialLights = room.getObjectsOfType(LightSource.class).stream()
                .filter(source -> !source.isNaturalLight())
                .toList();
        for (Desk desk : room.getObjectsOfType(Desk.class)) {
            if (!desk.requiresNaturalLight()) {
                continue;
            }
            List<Window> lighting = windows.stream()
                    .filter(w -> w.getLightZone().intersects(desk.getBounds()))
                    .toList();
            if (lighting.isEmpty()) {
                if (artificialLights.stream().anyMatch(source -> source.illuminates(desk.getBounds()))) {
                    continue;
                }
                violations.add(new RuleViolation(NAME, Severity.WARNING,
                        String.format("%s is not within %s of any window, so it gets too little natural light.",
                                RuleText.label(desk), RuleText.cm(Window.LIGHT_DEPTH)),
                        "Move the desk closer to a window (ideally with the window to your side), or place a floor lamp next to it.",
                        List.of(desk.getId())));
                continue;
            }
            Window nearest = lighting.stream()
                    .min(Comparator.comparingDouble(w -> centerDistance(w, desk)))
                    .orElseThrow();
            checkOrientation(desk, nearest, violations);
        }
        return violations;
    }

    private static void checkOrientation(Desk desk, Window window, List<RuleViolation> violations) {
        Direction view = desk.getUserViewDirection();
        Direction windowWall = window.getWallSide();
        if (windowWall == view.opposite()) {
            violations.add(new RuleViolation(NAME, Severity.WARNING,
                    String.format("%s is behind the user at %s, causing glare on the screen and a shadow on the desk.",
                            RuleText.label(window), RuleText.label(desk)),
                    "Rotate the desk 90 degrees so the window is to your side.",
                    List.of(desk.getId(), window.getId())));
        } else if (windowWall == view) {
            violations.add(new RuleViolation(NAME, Severity.WARNING,
                    String.format("The user at %s looks straight into %s; the bright backlight causes eye strain.",
                            RuleText.label(desk), RuleText.label(window)),
                    "Rotate the desk 90 degrees so the window is to your side, or add blinds.",
                    List.of(desk.getId(), window.getId())));
        }
    }

    private static double centerDistance(Window window, Desk desk) {
        return Math.hypot(window.getBounds().centerX() - desk.getBounds().centerX(),
                window.getBounds().centerY() - desk.getBounds().centerY());
    }
}
