package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.Desk;
import model.Room;
import model.RuleViolation;
import model.Severity;
import model.Window;
import model.FloorLamp;

/**
 * Tests desk placement relative to windows: enough daylight, and the window to the side
 * rather than in front (backlight) or behind (screen glare).
 */
class DeskLightingRuleTest {

    private final DeskLightingRule rule = new DeskLightingRule();
    private Room room;

    @BeforeEach
    void setUp() {
        room = new Room(400, 350, 0);
    }

    @Test
    @DisplayName("A room with no windows gives the desk too little natural light")
    void noWindows() {
        room.addObject(new Desk(0, 0));
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        assertTrue(violations.getFirst().getMessage().contains("natural light"));
    }

    @Test
    @DisplayName("A desk outside every window's light zone is too far away")
    void tooFar() {
        room.addObject(new Window(0, 0));
        room.addObject(new Desk(250, 290));
        assertEquals(1, rule.evaluate(room).size());
    }

    @Test
    @DisplayName("Window to the user's side is ideal: no violations")
    void windowToTheSide() {
        room.addObject(new Window("w", "Window", 0, 0, 120, 10, 270));
        room.addObject(new Desk(100, 0));
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("Window behind the user causes screen glare (WARNING)")
    void windowBehind() {
        room.addObject(new Window("w", "Window", 100, 340, 120, 10, 180));
        room.addObject(new Desk(100, 200));
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        assertEquals(Severity.WARNING, violations.getFirst().getSeverity());
        assertTrue(violations.getFirst().getMessage().contains("glare"));
    }

    @Test
    @DisplayName("Window directly in front of the user causes backlighting (WARNING)")
    void windowInFront() {
        room.addObject(new Window(100, 0));
        room.addObject(new Desk(100, 0));
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        assertTrue(violations.getFirst().getMessage().contains("backlight"));
    }

    @Test
    @DisplayName("With two lighting windows, the nearest one decides the orientation")
    void nearestWindowWins() {
        room.addObject(new Window("side", "Side", 0, 0, 120, 10, 270));
        room.addObject(new Window("front", "Front", 250, 0, 120, 10, 0));
        room.addObject(new Desk(20, 0));
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("A floor lamp within its light radius satisfies the lighting check of a desk far from any window")
    void floorLampLightsDesk() {
        room.addObject(new Window(0, 0));
        room.addObject(new Desk(250, 290));
        room.addObject(new FloorLamp(200, 300));
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("A floor lamp alone (no windows) is enough light when it is beside the desk")
    void floorLampWithoutWindows() {
        room.addObject(new Desk(0, 0));
        room.addObject(new FloorLamp(130, 0));
        assertTrue(rule.evaluate(room).isEmpty());
    }

    @Test
    @DisplayName("A floor lamp outside its light radius does not help: the low-light warning remains")
    void floorLampTooFar() {
        room.addObject(new Desk(0, 0));
        room.addObject(new FloorLamp(350, 300));
        List<RuleViolation> violations = rule.evaluate(room);
        assertEquals(1, violations.size());
        assertTrue(violations.getFirst().getMessage().contains("natural light"));
    }

    @Test
    @DisplayName("A larger light radius reaches a desk that the default radius would miss")
    void customLightRadius() {
        room.addObject(new Desk(0, 0));
        room.addObject(new FloorLamp("lamp", "Arc lamp", 350, 300, 40, 40, 0, 2500, 400));
        assertTrue(rule.evaluate(room).isEmpty());
    }
}
