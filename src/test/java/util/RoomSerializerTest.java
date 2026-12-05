package util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import com.google.gson.JsonParseException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import model.Bed;
import model.VanityTable;
import model.ShoeRack;
import model.FloorLamp;
import model.AirPurifier;
import model.Bookshelf;
import model.Chair;
import model.CoffeeTable;
import model.Desk;
import model.DiningTable;
import model.Door;
import model.Furniture;
import model.Mirror;
import model.Nightstand;
import model.Plant;
import model.Room;
import model.RoomObject;
import model.Rug;
import model.Sofa;
import model.TVStand;
import model.Wardrobe;
import model.Window;

/**
 * Tests JSON save/load: polymorphic round trips keep every field of every subclass, and corrupt
 * or invalid files are rejected with a clear exception.
 */
class RoomSerializerTest {

    private static Room sampleRoom() {
        Room room = new Room(500, 400, 45000);
        room.addObject(new Bed("bed-1", "Master bed", 0, 0, 160, 200, 0, 9000));
        room.addObject(new Desk("desk-1", "Study desk", 300, 10, 120, 60, 180, 3500));
        room.addObject(new Chair("chair-1", "Desk chair", 330, 70, 50, 50, 90, 1200));
        room.addObject(new Wardrobe("wardrobe-1", "Closet", 0, 300, 100, 60, 0, 5000, 70));
        room.addObject(new Sofa("sofa-1", "Couch", 200, 250, 200, 90, 0, 12000, 2));
        room.addObject(new Door("door-1", "Entrance", 490, 100, 90, 10, 90, false));
        room.addObject(new Window("window-1", "North window", 180, 0, 120, 10, 0));
        return room;
    }

    /** A room holding one of each Phase 3.5 furniture type, with non-default extra fields. */
    private static Room extendedRoom() {
        Room room = new Room(600, 500, 80000);
        room.addObject(new Rug("rug-1", "Living rug", 200, 200, 240, 160, 90, 3200));
        room.addObject(new Nightstand("ns-1", "Left nightstand", 0, 0, 45, 40, 0, 1100, 3));
        room.addObject(new Bookshelf("shelf-1", "Tall shelf", 100, 0, 90, 35, 0, 2600, 6));
        room.addObject(new TVStand("tv-1", "Media console", 400, 0, 160, 45, 180, 4800));
        room.addObject(new CoffeeTable("ct-1", "Oval table", 260, 260, 100, 60, 0, 2100, true));
        room.addObject(new DiningTable("dt-1", "Dining", 0, 300, 160, 90, 0, 7000, 6));
        room.addObject(new Mirror("mirror-1", "Hall mirror", 550, 200, 50, 30, 270, 1900));
        room.addObject(new Plant("plant-1", "Monstera", 550, 450, 45, 45, 0, 650));
        return room;
    }

    private static void assertSameObject(RoomObject expected, RoomObject actual) {
        assertEquals(expected.getClass(), actual.getClass());
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getName(), actual.getName());
        assertEquals(expected.getBounds(), actual.getBounds());
        assertEquals(expected.getWidth(), actual.getWidth());
        assertEquals(expected.getHeight(), actual.getHeight());
        assertEquals(expected.getRotation(), actual.getRotation());
        if (expected instanceof Furniture f) {
            assertEquals(f.getPrice(), ((Furniture) actual).getPrice());
        }
    }

    @Test
    @DisplayName("Round trip preserves room size, budget, object order and every field of all 7 types")
    void roundTrip() {
        Room original = sampleRoom();
        Room loaded = RoomSerializer.fromJson(RoomSerializer.toJson(original));

        assertEquals(original.getWidth(), loaded.getWidth());
        assertEquals(original.getHeight(), loaded.getHeight());
        assertEquals(original.getBudget(), loaded.getBudget());
        assertEquals(original.getTotalCost(), loaded.getTotalCost());
        List<RoomObject> expected = original.getObjects();
        List<RoomObject> actual = loaded.getObjects();
        assertEquals(expected.size(), actual.size());
        for (int i = 0; i < expected.size(); i++) {
            assertSameObject(expected.get(i), actual.get(i));
        }
        assertEquals(70, assertInstanceOf(Wardrobe.class, actual.get(3)).getDoorClearance());
        assertEquals(2, assertInstanceOf(Sofa.class, actual.get(4)).getSeatCount());
        assertEquals(false, assertInstanceOf(Door.class, actual.get(5)).isInwardOpening());
    }

    @Test
    @DisplayName("Round trip preserves every Phase 3.5 furniture type and its specific fields")
    void roundTripNewFurniture() {
        Room original = extendedRoom();
        Room loaded = RoomSerializer.fromJson(RoomSerializer.toJson(original));

        assertEquals(original.getTotalCost(), loaded.getTotalCost());
        List<RoomObject> expected = original.getObjects();
        List<RoomObject> actual = loaded.getObjects();
        assertEquals(expected.size(), actual.size());
        for (int i = 0; i < expected.size(); i++) {
            assertSameObject(expected.get(i), actual.get(i));
        }
        assertInstanceOf(Rug.class, actual.get(0));
        assertEquals(3, assertInstanceOf(Nightstand.class, actual.get(1)).getDrawerCount());
        assertEquals(6, assertInstanceOf(Bookshelf.class, actual.get(2)).getShelfCount());
        assertInstanceOf(TVStand.class, actual.get(3));
        assertTrue(assertInstanceOf(CoffeeTable.class, actual.get(4)).isRounded());
        assertEquals(6, assertInstanceOf(DiningTable.class, actual.get(5)).getSeatCount());
        assertInstanceOf(Mirror.class, actual.get(6));
        assertInstanceOf(Plant.class, actual.get(7));
        assertEquals(RoomSerializer.toJson(original), RoomSerializer.toJson(loaded));
    }

    @Test
    @DisplayName("Furniture standing on a rug loads without being rejected")
    void rugOverlapLoads() {
        Room loaded = RoomSerializer.fromJson(RoomSerializer.toJson(extendedRoom()));
        assertEquals(8, loaded.getObjectCount());
    }

    @Test
    @DisplayName("New types with missing or invalid specific fields are rejected")
    void invalidNewFurniture() {
        String base = "{\"type\":\"%s\",\"id\":\"x\",\"name\":\"X\",\"x\":0,\"y\":0,"
                + "\"width\":50,\"height\":40,\"rotation\":0,\"price\":100%s}";
        assertThrows(JsonParseException.class, () -> RoomSerializer.fromJson(roomJson(base.formatted("Nightstand", ""))));
        assertThrows(JsonParseException.class,
                () -> RoomSerializer.fromJson(roomJson(base.formatted("Nightstand", ",\"drawerCount\":1.5"))));
        assertThrows(JsonParseException.class,
                () -> RoomSerializer.fromJson(roomJson(base.formatted("Bookshelf", ",\"shelfCount\":0"))));
        assertThrows(JsonParseException.class,
                () -> RoomSerializer.fromJson(roomJson(base.formatted("Dining Table", ",\"seatCount\":0"))));
        assertThrows(JsonParseException.class, () -> RoomSerializer.fromJson(roomJson(base.formatted("Coffee Table", ""))));
        assertInstanceOf(Plant.class, RoomSerializer.fromJson(roomJson(base.formatted("Plant", ""))).getObjects().get(0));
    }

    @Test
    @DisplayName("JSON contains a type discriminator for each object")
    void typeDiscriminator() {
        String json = RoomSerializer.toJson(sampleRoom());
        assertTrue(json.contains("\"type\": \"Wardrobe\""));
        assertTrue(json.contains("\"formatVersion\": 1"));
    }

    @Test
    @DisplayName("save/load through a real file gives an identical JSON document")
    void fileRoundTrip(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("plan.json");
        Room original = sampleRoom();
        RoomSerializer.save(original, file);
        Room loaded = RoomSerializer.load(file);
        assertEquals(RoomSerializer.toJson(original), RoomSerializer.toJson(loaded));
    }

    @Test
    @DisplayName("An empty room round-trips")
    void emptyRoom() {
        Room loaded = RoomSerializer.fromJson(RoomSerializer.toJson(new Room(300, 300, 0)));
        assertEquals(0, loaded.getObjectCount());
    }

    @Test
    @DisplayName("Malformed JSON, unknown types and missing fields are rejected")
    void invalidFiles() {
        assertThrows(JsonParseException.class, () -> RoomSerializer.fromJson("{not json"));
        assertThrows(JsonParseException.class, () -> RoomSerializer.fromJson(""));
        assertThrows(JsonParseException.class, () -> RoomSerializer.fromJson(roomJson(
                "{\"type\":\"Lamp\",\"id\":\"l\",\"name\":\"L\",\"x\":0,\"y\":0,\"width\":1,\"height\":1,\"rotation\":0}")));
        assertThrows(JsonParseException.class, () -> RoomSerializer.fromJson(roomJson(
                "{\"type\":\"Bed\",\"id\":\"b\",\"name\":\"B\",\"x\":0,\"y\":0,\"width\":1,\"height\":1,\"rotation\":0}")));
    }

    @Test
    @DisplayName("Invalid values (out-of-bounds object, bad rotation, duplicate ids, wrong version) are rejected")
    void invalidValues() {
        String bed = "{\"type\":\"Bed\",\"id\":\"b\",\"name\":\"B\",\"x\":%s,\"y\":0,"
                + "\"width\":160,\"height\":200,\"rotation\":%s,\"price\":1}";
        assertThrows(JsonParseException.class, () -> RoomSerializer.fromJson(roomJson(bed.formatted("1000", "0"))));
        assertThrows(JsonParseException.class, () -> RoomSerializer.fromJson(roomJson(bed.formatted("0", "45"))));
        String dup = bed.formatted("0", "0");
        assertThrows(JsonParseException.class, () -> RoomSerializer.fromJson(roomJson(dup + "," + dup)));
        assertThrows(JsonParseException.class, () -> RoomSerializer.fromJson(
                "{\"formatVersion\":99,\"width\":400,\"height\":350,\"budget\":0,\"objects\":[]}"));
        assertThrows(JsonParseException.class, () -> RoomSerializer.fromJson(
                "{\"formatVersion\":1,\"width\":-5,\"height\":350,\"budget\":0,\"objects\":[]}"));
    }

    private static String roomJson(String objects) {
        return "{\"formatVersion\":1,\"width\":400,\"height\":350,\"budget\":0,\"objects\":[" + objects + "]}";
    }

    @Test
    @DisplayName("Round trip preserves every Phase 3.6 item and its specific fields")
    void roundTripApplianceFurniture() {
        Room original = new Room(500, 400, 30000);
        original.addObject(new FloorLamp("lamp-1", "Reading lamp", 20, 20, 40, 40, 90, 1700, 180));
        original.addObject(new AirPurifier("air-1", "HEPA", 200, 200, 35, 35, 0, 4200, 220));
        original.addObject(new ShoeRack("shoe-1", "Entry rack", 400, 300, 80, 30, 180, 950, 4));
        original.addObject(new VanityTable("van-1", "Dresser", 0, 300, 100, 45, 270, 5800));
        String json = RoomSerializer.toJson(original);
        assertTrue(json.contains("\"type\": \"Floor Lamp\""));
        assertTrue(json.contains("\"lightRadiusCm\": 180"));
        Room loaded = RoomSerializer.fromJson(json);

        List<RoomObject> expected = original.getObjects();
        List<RoomObject> actual = loaded.getObjects();
        assertEquals(expected.size(), actual.size());
        for (int i = 0; i < expected.size(); i++) {
            assertSameObject(expected.get(i), actual.get(i));
        }
        assertEquals(180, assertInstanceOf(FloorLamp.class, actual.get(0)).getLightRadiusCm());
        assertEquals(220, assertInstanceOf(AirPurifier.class, actual.get(1)).getCoverageRadiusCm());
        assertEquals(4, assertInstanceOf(ShoeRack.class, actual.get(2)).getTierCount());
        assertInstanceOf(VanityTable.class, actual.get(3));
        assertEquals(original.getTotalCost(), loaded.getTotalCost());
        assertEquals(json, RoomSerializer.toJson(loaded));
    }

    @Test
    @DisplayName("Phase 3.6 items with missing or invalid specific fields are rejected")
    void invalidApplianceFurniture() {
        String base = "{\"type\":\"%s\",\"id\":\"x\",\"name\":\"X\",\"x\":0,\"y\":0,"
                + "\"width\":40,\"height\":30,\"rotation\":0,\"price\":100%s}";
        assertThrows(JsonParseException.class, () -> RoomSerializer.fromJson(roomJson(base.formatted("Floor Lamp", ""))));
        assertThrows(JsonParseException.class,
                () -> RoomSerializer.fromJson(roomJson(base.formatted("Floor Lamp", ",\"lightRadiusCm\":0"))));
        assertThrows(JsonParseException.class,
                () -> RoomSerializer.fromJson(roomJson(base.formatted("Air Purifier", ",\"coverageRadiusCm\":-5"))));
        assertThrows(JsonParseException.class,
                () -> RoomSerializer.fromJson(roomJson(base.formatted("Shoe Rack", ",\"tierCount\":2.5"))));
        assertInstanceOf(VanityTable.class,
                RoomSerializer.fromJson(roomJson(base.formatted("Vanity Table", ""))).getObjects().get(0));
    }
}
