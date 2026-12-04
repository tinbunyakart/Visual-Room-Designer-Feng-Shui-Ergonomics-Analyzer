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
import model.Chair;
import model.Desk;
import model.Door;
import model.Furniture;
import model.Room;
import model.RoomObject;
import model.Sofa;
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
}
