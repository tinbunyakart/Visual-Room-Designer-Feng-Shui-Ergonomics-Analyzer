package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests the {@link Furniture} hierarchy: shared geometry from {@link RoomObject}, the
 * {@link Rotatable}/{@link Collidable}/{@link Priceable} contracts, and each subclass's own behavior.
 */
class FurnitureTest {

    @Test
    @DisplayName("Default constructors use each type's default size, price and a unique id")
    void defaults() {
        Bed bed = new Bed(0, 0);
        assertEquals(Bed.DEFAULT_WIDTH, bed.getWidth());
        assertEquals(Bed.DEFAULT_HEIGHT, bed.getHeight());
        assertEquals(Bed.DEFAULT_PRICE, bed.getPrice());
        assertEquals("Bed", bed.getName());
        assertEquals(0, bed.getRotation());
        assertNotEquals(bed.getId(), new Bed(0, 0).getId());
    }

    @Test
    @DisplayName("All five furniture types are Rotatable, Collidable and Priceable")
    void implementsCapabilities() {
        Furniture[] all = {new Bed(0, 0), new Desk(0, 0), new Wardrobe(0, 0), new Sofa(0, 0), new Chair(0, 0)};
        for (Furniture f : all) {
            assertInstanceOf(Rotatable.class, f);
            assertInstanceOf(Collidable.class, f);
            assertInstanceOf(Priceable.class, f);
        }
    }

    @ParameterizedTest(name = "rotation {0} -> facing {1}, bounds {2} x {3}")
    @CsvSource({"0, SOUTH, 160, 200", "90, WEST, 200, 160", "180, NORTH, 160, 200", "270, EAST, 200, 160"})
    @DisplayName("Rotation turns the facing clockwise and swaps width/height at 90 and 270")
    void rotationAffectsFacingAndBounds(int rotation, Direction facing, double w, double h) {
        Bed bed = new Bed("b", "Bed", 0, 0, 160, 200, rotation, 1000);
        assertEquals(facing, bed.getFacing());
        assertEquals(w, bed.getBounds().width());
        assertEquals(h, bed.getBounds().height());
    }

    @Test
    @DisplayName("Rotation angles are normalized; non-multiples of 90 are rejected")
    void rotationNormalization() {
        assertEquals(270, Rotatable.normalizeRotation(-90));
        assertEquals(90, Rotatable.normalizeRotation(450));
        assertEquals(0, Rotatable.normalizeRotation(360));
        assertThrows(IllegalArgumentException.class, () -> Rotatable.normalizeRotation(45));
        assertThrows(IllegalArgumentException.class, () -> new Bed("b", "Bed", 0, 0, 1, 1, 30, 0));
    }

    @Test
    @DisplayName("getBoundsAfterRotation predicts a footprint around the same center without changing the object")
    void predictedRotationKeepsCenter() {
        Wardrobe w = new Wardrobe(100, 100);
        Rect predicted = w.getBoundsAfterRotation(90);
        assertEquals(w.getBounds().centerX(), predicted.centerX(), 1e-9);
        assertEquals(w.getBounds().centerY(), predicted.centerY(), 1e-9);
        assertEquals(60, predicted.width());
        assertEquals(0, w.getRotation(), "query must not mutate");
    }

    @Test
    @DisplayName("Bed: foot follows the facing, headboard is the opposite side")
    void bedOrientation() {
        Bed bed = new Bed("b", "Bed", 0, 0, 160, 200, 90, 1000);
        assertEquals(Direction.WEST, bed.getFootDirection());
        assertEquals(Direction.EAST, bed.getHeadboardDirection());
    }

    @Test
    @DisplayName("Desk: needs natural light, user looks toward the back, needs seating clearance")
    void deskBehavior() {
        Desk desk = new Desk(0, 0);
        assertTrue(desk.requiresNaturalLight());
        assertEquals(Direction.NORTH, desk.getUserViewDirection());
        assertEquals(Desk.SEATING_CLEARANCE, desk.getRequiredFrontClearance());
    }

    @Test
    @DisplayName("Wardrobe: front clearance equals its door clearance, which must be positive")
    void wardrobeBehavior() {
        Wardrobe w = new Wardrobe("w", "W", 0, 0, 100, 60, 0, 10, 80);
        assertEquals(80, w.getRequiredFrontClearance());
        assertThrows(IllegalArgumentException.class, () -> new Wardrobe("w", "W", 0, 0, 100, 60, 0, 10, 0));
    }

    @Test
    @DisplayName("Sofa: has a seat count (at least 1) and needs leg room")
    void sofaBehavior() {
        assertEquals(Sofa.DEFAULT_SEAT_COUNT, new Sofa(0, 0).getSeatCount());
        assertEquals(Sofa.LEG_ROOM, new Sofa(0, 0).getRequiredFrontClearance());
        assertThrows(IllegalArgumentException.class, () -> new Sofa("s", "S", 0, 0, 1, 1, 0, 1, 0));
    }

    @Test
    @DisplayName("Chair: may overlap a desk only, and is easily movable")
    void chairBehavior() {
        Chair chair = new Chair(0, 0);
        assertTrue(chair.canOverlap(new Desk(0, 0)));
        assertFalse(chair.canOverlap(new Bed(0, 0)));
        assertTrue(chair.isEasilyMovable());
        assertFalse(new Bed(0, 0).isEasilyMovable());
        assertEquals(0, new Bed(0, 0).getRequiredFrontClearance());
    }

    @Test
    @DisplayName("collidesWith uses footprint overlap")
    void collidesWith() {
        assertTrue(new Bed(0, 0).collidesWith(new Desk(100, 100)));
        assertFalse(new Bed(0, 0).collidesWith(new Desk(160, 0)));
    }

    @Test
    @DisplayName("Invalid price, size, name and id are rejected")
    void validation() {
        Bed bed = new Bed(0, 0);
        assertThrows(IllegalArgumentException.class, () -> bed.setPrice(-1));
        assertThrows(IllegalArgumentException.class, () -> bed.setName(" "));
        assertThrows(IllegalArgumentException.class, () -> new Bed("b", "Bed", 0, 0, 0, 10, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Bed("b", "Bed", 0, 0, 10, 10, 0, -5));
        assertThrows(IllegalArgumentException.class, () -> new Bed("", "Bed", 0, 0, 10, 10, 0, 1));
        assertThrows(NullPointerException.class, () -> new Bed("b", null, 0, 0, 10, 10, 0, 1));
        bed.setPrice(0);
        assertEquals(0, bed.getPrice());
    }
}
