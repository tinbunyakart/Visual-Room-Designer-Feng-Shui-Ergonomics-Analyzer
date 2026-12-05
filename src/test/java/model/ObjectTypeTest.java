package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Tests the palette catalog/factory used by the UI to create new objects.
 */
class ObjectTypeTest {

    @ParameterizedTest(name = "{0}")
    @EnumSource(ObjectType.class)
    @DisplayName("Each type creates an object of matching type name, default size and requested placement")
    void createsMatchingObject(ObjectType type) {
        RoomObject object = type.create(10, 20, 180);
        assertEquals(type.getDisplayName(), object.getTypeName());
        assertEquals(type.getDefaultWidth(), object.getWidth());
        assertEquals(type.getDefaultHeight(), object.getHeight());
        assertEquals(10, object.getX());
        assertEquals(180, object.getRotation());
        assertEquals(type.isStructure(), object instanceof RoomStructure);
        assertNotEquals(object.getId(), type.create(10, 20, 180).getId());
    }

    @Test
    @DisplayName("Categories group 17 furniture types (Bedroom 5, Living & Study 6, Storage & Decor 4, Lighting & Appliances 2) and 2 structures")
    void categories() {
        assertEquals(5, ObjectType.inCategory(ObjectType.Category.BEDROOM).size());
        assertEquals(6, ObjectType.inCategory(ObjectType.Category.LIVING_STUDY).size());
        assertEquals(4, ObjectType.inCategory(ObjectType.Category.STORAGE_DECOR).size());
        assertEquals(2, ObjectType.inCategory(ObjectType.Category.LIGHTING_APPLIANCES).size());
        assertEquals(2, ObjectType.inCategory(ObjectType.Category.STRUCTURE).size());
        assertInstanceOf(Furniture.class, ObjectType.SOFA.create(0, 0, 0));
        assertInstanceOf(Rug.class, ObjectType.RUG.create(0, 0, 0));
        assertInstanceOf(TVStand.class, ObjectType.TV_STAND.create(0, 0, 0));
        assertInstanceOf(VanityTable.class, ObjectType.VANITY_TABLE.create(0, 0, 0));
        assertInstanceOf(ShoeRack.class, ObjectType.SHOE_RACK.create(0, 0, 0));
        assertInstanceOf(FloorLamp.class, ObjectType.FLOOR_LAMP.create(0, 0, 0));
        assertInstanceOf(AirPurifier.class, ObjectType.AIR_PURIFIER.create(0, 0, 0));
    }

    @Test
    @DisplayName("fromName resolves drag-and-drop payloads and rejects unknown names")
    void fromName() {
        assertEquals(ObjectType.DOOR, ObjectType.fromName("DOOR").orElseThrow());
        assertFalse(ObjectType.fromName("LAMP").isPresent());
        assertTrue(ObjectType.fromName("BED").isPresent());
    }
}
