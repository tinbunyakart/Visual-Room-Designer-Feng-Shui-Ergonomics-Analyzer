package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests the Phase 3.6 items ({@link FloorLamp}, {@link AirPurifier}, {@link ShoeRack},
 * {@link VanityTable}) and the {@link Reflective} and {@link LightSource} interfaces.
 */
class ApplianceFurnitureTest {

    @Test
    @DisplayName("Convenience constructors use each type's defaults and type name")
    void defaults() {
        List<Furniture> items = List.of(new FloorLamp(0, 0), new AirPurifier(0, 0), new ShoeRack(0, 0),
                new VanityTable(0, 0));
        List<String> names = List.of(FloorLamp.TYPE_NAME, AirPurifier.TYPE_NAME, ShoeRack.TYPE_NAME,
                VanityTable.TYPE_NAME);
        for (int i = 0; i < items.size(); i++) {
            Furniture f = items.get(i);
            assertEquals(names.get(i), f.getTypeName());
            assertEquals(names.get(i), f.getName());
            assertEquals(0, f.getRotation());
            assertTrue(f.getPrice() > 0, f.getTypeName() + " should have a default price");
        }
        assertEquals(FloorLamp.DEFAULT_LIGHT_RADIUS, new FloorLamp(0, 0).getLightRadiusCm());
        assertEquals(AirPurifier.DEFAULT_COVERAGE_RADIUS, new AirPurifier(0, 0).getCoverageRadiusCm());
        assertEquals(ShoeRack.DEFAULT_TIER_COUNT, new ShoeRack(0, 0).getTierCount());
    }

    @Test
    @DisplayName("Invalid light radius, coverage radius and tier count are rejected")
    void validation() {
        assertThrows(IllegalArgumentException.class,
                () -> new FloorLamp("l", "L", 0, 0, 40, 40, 0, 100, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new FloorLamp("l", "L", 0, 0, 40, 40, 0, 100, Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> new AirPurifier("a", "A", 0, 0, 35, 35, 0, 100, -10));
        assertThrows(IllegalArgumentException.class,
                () -> new ShoeRack("s", "S", 0, 0, 80, 30, 0, 100, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new VanityTable("v", "V", 0, 0, 100, 45, 0, -1));
    }

    @Test
    @DisplayName("Orientation: shoe rack access, vanity seating and mirror all follow the rotation")
    void orientations() {
        ShoeRack rack = new ShoeRack("s", "S", 0, 0, 80, 30, 90, 100, 3);
        assertEquals(Direction.WEST, rack.getAccessDirection());
        VanityTable vanity = new VanityTable("v", "V", 0, 0, 100, 45, 270, 100);
        assertEquals(Direction.EAST, vanity.getSeatingDirection());
        assertEquals(Direction.EAST, vanity.getReflectionDirection());
        assertEquals(Direction.SOUTH, new VanityTable(0, 0).getReflectionDirection());
    }

    @Test
    @DisplayName("Front clearances and polymorphic hooks of the new items")
    void hooks() {
        assertEquals(ShoeRack.ACCESS_CLEARANCE, new ShoeRack(0, 0).getRequiredFrontClearance());
        assertEquals(VanityTable.SEATING_CLEARANCE, new VanityTable(0, 0).getRequiredFrontClearance());
        assertEquals(0, new AirPurifier(0, 0).getRequiredFrontClearance());
        assertTrue(new VanityTable(0, 0).canTuckChairUnder());
        assertTrue(new Chair(0, 0).canOverlap(new VanityTable(0, 0)));
        assertTrue(new FloorLamp(0, 0).isEasilyMovable());
        assertFalse(new AirPurifier(0, 0).isFloorCovering());
    }

    @Test
    @DisplayName("Mirror and VanityTable are both Reflective and detect what is in front of the glass")
    void reflectivePolymorphism() {
        Rect inFront = new Rect(0, 200, 100, 100);
        List<Reflective> reflective = List.of(new Mirror(20, 0), new VanityTable(0, 0));
        for (Reflective r : reflective) {
            assertTrue(r.reflects(inFront));
            assertFalse(r.reflects(new Rect(300, 200, 50, 50)));
        }
    }

    @Test
    @DisplayName("FloorLamp lights targets within its radius of its center; Window is a natural LightSource")
    void lightSources() {
        FloorLamp lamp = new FloorLamp(0, 0);
        assertFalse(lamp.isNaturalLight());
        assertTrue(lamp.illuminates(new Rect(20 + 100, 0, 50, 50)));
        assertTrue(lamp.illuminates(new Rect(20 + 150, 20, 10, 10)));
        assertFalse(lamp.illuminates(new Rect(20 + 151, 20, 10, 10)));
        assertFalse(lamp.illuminates(new Rect(200, 200, 10, 10)));

        LightSource window = assertInstanceOf(LightSource.class, new Window(0, 0));
        assertTrue(window.isNaturalLight());
        assertTrue(window.illuminates(new Rect(0, 100, 50, 50)));
        assertFalse(window.illuminates(new Rect(0, 300, 50, 50)));
    }

    @Test
    @DisplayName("AirPurifier coverage area and intake zone")
    void purifierGeometry() {
        AirPurifier purifier = new AirPurifier("a", "A", 100, 100, 30, 40, 0, 100, 100);
        assertEquals(Math.PI * 100 * 100, purifier.getCoverageArea(), 1e-9);
        assertEquals(new Rect(80, 80, 70, 80), purifier.getIntakeZone());
    }

    @Test
    @DisplayName("Rect.distanceTo measures edge-to-edge distance, 0 when touching")
    void rectDistance() {
        Rect a = new Rect(0, 0, 10, 10);
        assertEquals(0, a.distanceTo(new Rect(10, 0, 5, 5)));
        assertEquals(5, a.distanceTo(new Rect(15, 0, 5, 5)));
        assertEquals(5, a.distanceTo(new Rect(13, 14, 5, 5)));
    }
}
