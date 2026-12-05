package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests the Phase 3.5 furniture subclasses: defaults, validation, orientation hooks and the
 * polymorphic overlap and floor-covering behavior.
 */
class NewFurnitureTest {

    @Test
    @DisplayName("Convenience constructors use each type's defaults and type name")
    void defaults() {
        List<Furniture> items = List.of(new Nightstand(0, 0), new Bookshelf(0, 0), new TVStand(0, 0),
                new CoffeeTable(0, 0), new DiningTable(0, 0), new Mirror(0, 0), new Plant(0, 0), new Rug(0, 0));
        List<String> names = List.of(Nightstand.TYPE_NAME, Bookshelf.TYPE_NAME, TVStand.TYPE_NAME,
                CoffeeTable.TYPE_NAME, DiningTable.TYPE_NAME, Mirror.TYPE_NAME, Plant.TYPE_NAME, Rug.TYPE_NAME);
        for (int i = 0; i < items.size(); i++) {
            Furniture f = items.get(i);
            assertEquals(names.get(i), f.getTypeName());
            assertEquals(names.get(i), f.getName());
            assertEquals(0, f.getRotation());
            assertTrue(f.getPrice() > 0, f.getTypeName() + " should have a default price");
        }
        assertEquals(Nightstand.DEFAULT_DRAWER_COUNT, new Nightstand(0, 0).getDrawerCount());
        assertEquals(Bookshelf.DEFAULT_SHELF_COUNT, new Bookshelf(0, 0).getShelfCount());
        assertEquals(DiningTable.DEFAULT_SEAT_COUNT, new DiningTable(0, 0).getSeatCount());
        assertFalse(new CoffeeTable(0, 0).isRounded());
    }

    @Test
    @DisplayName("Invalid drawer, shelf and seat counts are rejected")
    void validation() {
        assertThrows(IllegalArgumentException.class,
                () -> new Nightstand("n", "N", 0, 0, 45, 40, 0, 100, -1));
        assertThrows(IllegalArgumentException.class,
                () -> new Bookshelf("b", "B", 0, 0, 80, 30, 0, 100, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new DiningTable("d", "D", 0, 0, 140, 80, 0, 100, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new Rug("r", "R", 0, 0, 200, 140, 0, -5));
    }

    @Test
    @DisplayName("Front clearances: drawers, shelves and seating need space; decor items do not")
    void frontClearances() {
        assertEquals(Nightstand.DRAWER_CLEARANCE, new Nightstand(0, 0).getRequiredFrontClearance());
        assertEquals(0, new Nightstand("n", "N", 0, 0, 45, 40, 0, 100, 0).getRequiredFrontClearance());
        assertEquals(Bookshelf.ACCESS_CLEARANCE, new Bookshelf(0, 0).getRequiredFrontClearance());
        assertEquals(DiningTable.SEATING_CLEARANCE, new DiningTable(0, 0).getRequiredFrontClearance());
        assertEquals(0, new TVStand(0, 0).getRequiredFrontClearance());
        assertEquals(0, new Plant(0, 0).getRequiredFrontClearance());
        assertEquals(0, new Rug(0, 0).getRequiredFrontClearance());
    }

    @Test
    @DisplayName("Orientation hooks follow rotation: drawers, TV screen and mirror glass")
    void orientation() {
        Room room = new Room(400, 400, 0);
        Mirror mirror = new Mirror(100, 100);
        TVStand tv = new TVStand(100, 200);
        Nightstand nightstand = new Nightstand(300, 300);
        room.addObject(mirror);
        room.addObject(tv);
        room.addObject(nightstand);
        assertEquals(Direction.SOUTH, mirror.getReflectionDirection());
        assertEquals(Direction.SOUTH, tv.getScreenDirection());
        assertEquals(Direction.SOUTH, nightstand.getDrawerDirection());
        assertTrue(room.rotateObjectClockwise(mirror.getId()));
        assertTrue(room.rotateObjectClockwise(tv.getId()));
        assertEquals(Direction.WEST, mirror.getReflectionDirection());
        assertEquals(Direction.WEST, tv.getScreenDirection());
    }

    @Test
    @DisplayName("Mirror.reflects is true only for footprints in line beyond its glass")
    void mirrorReflects() {
        Mirror mirror = new Mirror(100, 0);
        assertTrue(mirror.reflects(new Rect(80, 200, 100, 100)));
        assertFalse(mirror.reflects(new Rect(300, 200, 100, 100)));
        assertFalse(mirror.reflects(new Rect(80, -200, 100, 100)));
    }

    @Test
    @DisplayName("A plant's pot diameter is the smaller side of its footprint")
    void plantPot() {
        assertEquals(Plant.DEFAULT_WIDTH, new Plant(0, 0).getPotDiameter());
        assertEquals(30, new Plant("p", "P", 0, 0, 30, 50, 0, 100).getPotDiameter());
    }

    @Test
    @DisplayName("Only a rug is a floor covering; it may overlap anything except another rug")
    void rugOverlapRules() {
        Rug rug = new Rug(0, 0);
        assertTrue(rug.isFloorCovering());
        assertFalse(new Bed(0, 0).isFloorCovering());
        assertFalse(new Plant(0, 0).isFloorCovering());
        assertTrue(rug.canOverlap(new Bed(0, 0)));
        assertTrue(rug.canOverlap(new CoffeeTable(0, 0)));
        assertTrue(rug.canOverlap(new Door(0, 0)));
        assertFalse(rug.canOverlap(new Rug(10, 10)));
    }

    @Test
    @DisplayName("Chairs may be tucked under desks and dining tables, but not under a coffee table")
    void chairTuckRules() {
        Chair chair = new Chair(0, 0);
        assertTrue(new DiningTable(0, 0).canTuckChairUnder());
        assertTrue(new Desk(0, 0).canTuckChairUnder());
        assertTrue(chair.canOverlap(new DiningTable(0, 0)));
        assertTrue(chair.canOverlap(new Desk(0, 0)));
        assertFalse(chair.canOverlap(new CoffeeTable(0, 0)));
        assertFalse(chair.canOverlap(new Bed(0, 0)));
    }

    @Test
    @DisplayName("Every new furniture item counts toward the room's total cost, including a rug")
    void pricesCounted() {
        Room room = new Room(800, 800, 0);
        room.addObject(new Rug(0, 0));
        room.addObject(new Plant(300, 0));
        room.addObject(new Mirror(400, 0));
        assertEquals(Rug.DEFAULT_PRICE + Plant.DEFAULT_PRICE + Mirror.DEFAULT_PRICE, room.getTotalCost());
    }
}
