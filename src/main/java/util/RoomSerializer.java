package util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import model.Room;
import model.RoomObject;

/**
 * Saves and loads {@link Room} plans as JSON using Gson.
 *
 * <p>The polymorphic {@code List<RoomObject>} is handled by {@link RoomObjectTypeAdapter}, which
 * is registered for the whole {@code RoomObject} type hierarchy and stores a {@code "type"}
 * field for each element. Loading rebuilds the room through {@link Room#addObject(RoomObject)},
 * so a corrupted file can never create a room with objects outside its walls.</p>
 */
public final class RoomSerializer {

    /** Version number written to every file to allow future format changes. */
    public static final int FORMAT_VERSION = 1;

    private static final Gson GSON = new GsonBuilder()
            .registerTypeHierarchyAdapter(RoomObject.class, new RoomObjectTypeAdapter().nullSafe())
            .setPrettyPrinting()
            .create();

    /**
     * Flat JSON shape of a room file.
     *
     * @param formatVersion file format version
     * @param width         room width (cm)
     * @param height        room depth (cm)
     * @param budget        furniture budget
     * @param objects       all objects in placement order
     */
    private record RoomData(int formatVersion, double width, double height, double budget,
                            List<RoomObject> objects) {
    }

    private RoomSerializer() {
    }

    /**
     * Converts a room to a JSON string.
     *
     * @param room the room
     * @return pretty-printed JSON
     * @throws NullPointerException if {@code room} is null
     */
    public static String toJson(Room room) {
        Objects.requireNonNull(room, "room must not be null");
        RoomData data = new RoomData(FORMAT_VERSION, room.getWidth(), room.getHeight(), room.getBudget(),
                room.getObjects());
        return GSON.toJson(data);
    }

    /**
     * Rebuilds a room from a JSON string.
     *
     * @param json the JSON text
     * @return the reconstructed room
     * @throws JsonParseException if the JSON is malformed, uses an unsupported version, contains an
     *                            unknown type or invalid values, or places an object outside the room
     */
    public static Room fromJson(String json) {
        Objects.requireNonNull(json, "json must not be null");
        RoomData data;
        try {
            data = GSON.fromJson(json, RoomData.class);
        } catch (JsonParseException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new JsonParseException("Malformed room file: " + e.getMessage(), e);
        }
        if (data == null) {
            throw new JsonParseException("Room file is empty");
        }
        if (data.formatVersion() != FORMAT_VERSION) {
            throw new JsonParseException("Unsupported room file version: " + data.formatVersion());
        }
        Room room;
        try {
            room = new Room(data.width(), data.height(), data.budget());
        } catch (IllegalArgumentException e) {
            throw new JsonParseException("Invalid room: " + e.getMessage(), e);
        }
        if (data.objects() != null) {
            for (RoomObject object : data.objects()) {
                if (object == null) {
                    throw new JsonParseException("Room file contains a null object");
                }
                try {
                    if (!room.addObject(object)) {
                        throw new JsonParseException(object.getTypeName() + " '" + object.getId()
                                + "' lies outside the room");
                    }
                } catch (IllegalArgumentException e) {
                    throw new JsonParseException(e.getMessage(), e);
                }
            }
        }
        return room;
    }

    /**
     * Writes a room to a UTF-8 JSON file, replacing it if it exists.
     *
     * @param room the room
     * @param file destination path
     * @throws IOException if the file cannot be written
     */
    public static void save(Room room, Path file) throws IOException {
        Files.writeString(file, toJson(room), StandardCharsets.UTF_8);
    }

    /**
     * Reads a room from a UTF-8 JSON file.
     *
     * @param file source path
     * @return the reconstructed room
     * @throws IOException        if the file cannot be read
     * @throws JsonParseException if the content is not a valid room file
     */
    public static Room load(Path file) throws IOException {
        return fromJson(Files.readString(file, StandardCharsets.UTF_8));
    }
}
