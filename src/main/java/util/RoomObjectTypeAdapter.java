package util;

import java.io.IOException;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import model.AirPurifier;
import model.Bed;
import model.Bookshelf;
import model.Chair;
import model.CoffeeTable;
import model.Desk;
import model.DiningTable;
import model.Door;
import model.FloorLamp;
import model.Furniture;
import model.Mirror;
import model.Nightstand;
import model.Plant;
import model.RoomObject;
import model.Rug;
import model.ShoeRack;
import model.Sofa;
import model.TVStand;
import model.VanityTable;
import model.Wardrobe;
import model.Window;

/**
 * Gson adapter that writes any {@link RoomObject} subclass with a {@code "type"} discriminator
 * and reads it back as the correct concrete class.
 *
 * <p>Objects are rebuilt through their public constructors, so every value loaded from a file goes
 * through the same validation as objects created in the app. Reflection is not used.</p>
 */
final class RoomObjectTypeAdapter extends TypeAdapter<RoomObject> {

    static final String TYPE = "type";
    private static final String ID = "id";
    private static final String NAME = "name";
    private static final String X = "x";
    private static final String Y = "y";
    private static final String WIDTH = "width";
    private static final String HEIGHT = "height";
    private static final String ROTATION = "rotation";
    private static final String PRICE = "price";
    private static final String DOOR_CLEARANCE = "doorClearance";
    private static final String SEAT_COUNT = "seatCount";
    private static final String INWARD_OPENING = "inwardOpening";
    private static final String DRAWER_COUNT = "drawerCount";
    private static final String SHELF_COUNT = "shelfCount";
    private static final String ROUNDED = "rounded";
    private static final String LIGHT_RADIUS = "lightRadiusCm";
    private static final String COVERAGE_RADIUS = "coverageRadiusCm";
    private static final String TIER_COUNT = "tierCount";

    /**
     * Writes one object as a JSON object.
     *
     * @param out    the JSON writer
     * @param object the object to write (never null; null handling is added by {@code nullSafe()})
     * @throws IOException if writing fails
     */
    @Override
    public void write(JsonWriter out, RoomObject object) throws IOException {
        out.beginObject();
        out.name(TYPE).value(object.getTypeName());
        out.name(ID).value(object.getId());
        out.name(NAME).value(object.getName());
        out.name(X).value(object.getX());
        out.name(Y).value(object.getY());
        out.name(WIDTH).value(object.getWidth());
        out.name(HEIGHT).value(object.getHeight());
        out.name(ROTATION).value(object.getRotation());
        if (object instanceof Furniture furniture) {
            out.name(PRICE).value(furniture.getPrice());
        }
        switch (object) {
            case Wardrobe wardrobe -> out.name(DOOR_CLEARANCE).value(wardrobe.getDoorClearance());
            case Sofa sofa -> out.name(SEAT_COUNT).value(sofa.getSeatCount());
            case DiningTable table -> out.name(SEAT_COUNT).value(table.getSeatCount());
            case Nightstand nightstand -> out.name(DRAWER_COUNT).value(nightstand.getDrawerCount());
            case Bookshelf bookshelf -> out.name(SHELF_COUNT).value(bookshelf.getShelfCount());
            case CoffeeTable coffeeTable -> out.name(ROUNDED).value(coffeeTable.isRounded());
            case FloorLamp lamp -> out.name(LIGHT_RADIUS).value(lamp.getLightRadiusCm());
            case AirPurifier purifier -> out.name(COVERAGE_RADIUS).value(purifier.getCoverageRadiusCm());
            case ShoeRack rack -> out.name(TIER_COUNT).value(rack.getTierCount());
            case Door door -> out.name(INWARD_OPENING).value(door.isInwardOpening());
            default -> { }
        }
        out.endObject();
    }

    /**
     * Reads one object and creates the concrete subclass named by its {@code "type"} field.
     *
     * @param in the JSON reader
     * @return the reconstructed object
     * @throws IOException        if reading fails
     * @throws JsonParseException if the type is unknown, a field is missing, or a value is invalid
     */
    @Override
    public RoomObject read(JsonReader in) throws IOException {
        JsonElement element = JsonParser.parseReader(in);
        if (!element.isJsonObject()) {
            throw new JsonParseException("Room object must be a JSON object");
        }
        JsonObject json = element.getAsJsonObject();
        String type = string(json, TYPE);
        String id = string(json, ID);
        String name = string(json, NAME);
        double x = number(json, X);
        double y = number(json, Y);
        double width = number(json, WIDTH);
        double height = number(json, HEIGHT);
        int rotation = (int) number(json, ROTATION);
        try {
            return switch (type) {
                case Bed.TYPE_NAME -> new Bed(id, name, x, y, width, height, rotation, number(json, PRICE));
                case Desk.TYPE_NAME -> new Desk(id, name, x, y, width, height, rotation, number(json, PRICE));
                case Chair.TYPE_NAME -> new Chair(id, name, x, y, width, height, rotation, number(json, PRICE));
                case Wardrobe.TYPE_NAME -> new Wardrobe(id, name, x, y, width, height, rotation,
                        number(json, PRICE), number(json, DOOR_CLEARANCE));
                case Sofa.TYPE_NAME -> new Sofa(id, name, x, y, width, height, rotation,
                        number(json, PRICE), (int) number(json, SEAT_COUNT));
                case Nightstand.TYPE_NAME -> new Nightstand(id, name, x, y, width, height, rotation,
                        number(json, PRICE), integer(json, DRAWER_COUNT));
                case Bookshelf.TYPE_NAME -> new Bookshelf(id, name, x, y, width, height, rotation,
                        number(json, PRICE), integer(json, SHELF_COUNT));
                case TVStand.TYPE_NAME -> new TVStand(id, name, x, y, width, height, rotation, number(json, PRICE));
                case CoffeeTable.TYPE_NAME -> new CoffeeTable(id, name, x, y, width, height, rotation,
                        number(json, PRICE), bool(json, ROUNDED));
                case DiningTable.TYPE_NAME -> new DiningTable(id, name, x, y, width, height, rotation,
                        number(json, PRICE), integer(json, SEAT_COUNT));
                case Mirror.TYPE_NAME -> new Mirror(id, name, x, y, width, height, rotation, number(json, PRICE));
                case Plant.TYPE_NAME -> new Plant(id, name, x, y, width, height, rotation, number(json, PRICE));
                case Rug.TYPE_NAME -> new Rug(id, name, x, y, width, height, rotation, number(json, PRICE));
                case FloorLamp.TYPE_NAME -> new FloorLamp(id, name, x, y, width, height, rotation,
                        number(json, PRICE), number(json, LIGHT_RADIUS));
                case AirPurifier.TYPE_NAME -> new AirPurifier(id, name, x, y, width, height, rotation,
                        number(json, PRICE), number(json, COVERAGE_RADIUS));
                case ShoeRack.TYPE_NAME -> new ShoeRack(id, name, x, y, width, height, rotation,
                        number(json, PRICE), integer(json, TIER_COUNT));
                case VanityTable.TYPE_NAME -> new VanityTable(id, name, x, y, width, height, rotation,
                        number(json, PRICE));
                case Door.TYPE_NAME -> new Door(id, name, x, y, width, height, rotation,
                        bool(json, INWARD_OPENING));
                case Window.TYPE_NAME -> new Window(id, name, x, y, width, height, rotation);
                default -> throw new JsonParseException("Unknown room object type: " + type);
            };
        } catch (IllegalArgumentException e) {
            throw new JsonParseException("Invalid " + type + " '" + id + "': " + e.getMessage(), e);
        }
    }

    private static JsonElement required(JsonObject json, String key) {
        JsonElement value = json.get(key);
        if (value == null || value.isJsonNull()) {
            throw new JsonParseException("Missing field '" + key + "'");
        }
        return value;
    }

    private static String string(JsonObject json, String key) {
        return required(json, key).getAsString();
    }

    private static double number(JsonObject json, String key) {
        try {
            return required(json, key).getAsDouble();
        } catch (NumberFormatException | UnsupportedOperationException | IllegalStateException e) {
            throw new JsonParseException("Field '" + key + "' must be a number", e);
        }
    }

    private static int integer(JsonObject json, String key) {
        double value = number(json, key);
        if (value != Math.rint(value)) {
            throw new JsonParseException("Field '" + key + "' must be a whole number");
        }
        return (int) value;
    }

    private static boolean bool(JsonObject json, String key) {
        return required(json, key).getAsBoolean();
    }
}
