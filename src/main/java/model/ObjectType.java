package model;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Catalog of every object type the user can place, grouped by {@link Category}. Each constant
 * knows its default footprint and how to create a new instance at a given position and rotation.
 * The palette and drag-and-drop code use this instead of calling constructors directly.
 */
public enum ObjectType {

    /** A bed with headboard and foot orientation. */
    BED(Bed.TYPE_NAME, Category.BEDROOM, Bed.DEFAULT_WIDTH, Bed.DEFAULT_HEIGHT,
            (x, y, r) -> new Bed(newId(), Bed.TYPE_NAME, x, y, Bed.DEFAULT_WIDTH, Bed.DEFAULT_HEIGHT, r,
                    Bed.DEFAULT_PRICE)),
    /** A bedside table with drawers. */
    NIGHTSTAND(Nightstand.TYPE_NAME, Category.BEDROOM, Nightstand.DEFAULT_WIDTH, Nightstand.DEFAULT_HEIGHT,
            (x, y, r) -> new Nightstand(newId(), Nightstand.TYPE_NAME, x, y, Nightstand.DEFAULT_WIDTH,
                    Nightstand.DEFAULT_HEIGHT, r, Nightstand.DEFAULT_PRICE, Nightstand.DEFAULT_DRAWER_COUNT)),
    /** A wardrobe with hinged doors. */
    WARDROBE(Wardrobe.TYPE_NAME, Category.BEDROOM, Wardrobe.DEFAULT_WIDTH, Wardrobe.DEFAULT_HEIGHT,
            (x, y, r) -> new Wardrobe(newId(), Wardrobe.TYPE_NAME, x, y, Wardrobe.DEFAULT_WIDTH,
                    Wardrobe.DEFAULT_HEIGHT, r, Wardrobe.DEFAULT_PRICE, Wardrobe.DEFAULT_DOOR_CLEARANCE)),
    /** A full-length standing mirror. */
    MIRROR(Mirror.TYPE_NAME, Category.BEDROOM, Mirror.DEFAULT_WIDTH, Mirror.DEFAULT_HEIGHT,
            (x, y, r) -> new Mirror(newId(), Mirror.TYPE_NAME, x, y, Mirror.DEFAULT_WIDTH, Mirror.DEFAULT_HEIGHT, r,
                    Mirror.DEFAULT_PRICE)),
    /** A dressing table with a built-in mirror. */
    VANITY_TABLE(VanityTable.TYPE_NAME, Category.BEDROOM, VanityTable.DEFAULT_WIDTH, VanityTable.DEFAULT_HEIGHT,
            (x, y, r) -> new VanityTable(newId(), VanityTable.TYPE_NAME, x, y, VanityTable.DEFAULT_WIDTH,
                    VanityTable.DEFAULT_HEIGHT, r, VanityTable.DEFAULT_PRICE)),
    /** A work desk that needs natural light. */
    DESK(Desk.TYPE_NAME, Category.LIVING_STUDY, Desk.DEFAULT_WIDTH, Desk.DEFAULT_HEIGHT,
            (x, y, r) -> new Desk(newId(), Desk.TYPE_NAME, x, y, Desk.DEFAULT_WIDTH, Desk.DEFAULT_HEIGHT, r,
                    Desk.DEFAULT_PRICE)),
    /** A light chair. */
    CHAIR(Chair.TYPE_NAME, Category.LIVING_STUDY, Chair.DEFAULT_WIDTH, Chair.DEFAULT_HEIGHT,
            (x, y, r) -> new Chair(newId(), Chair.TYPE_NAME, x, y, Chair.DEFAULT_WIDTH, Chair.DEFAULT_HEIGHT, r,
                    Chair.DEFAULT_PRICE)),
    /** A multi-seat sofa. */
    SOFA(Sofa.TYPE_NAME, Category.LIVING_STUDY, Sofa.DEFAULT_WIDTH, Sofa.DEFAULT_HEIGHT,
            (x, y, r) -> new Sofa(newId(), Sofa.TYPE_NAME, x, y, Sofa.DEFAULT_WIDTH, Sofa.DEFAULT_HEIGHT, r,
                    Sofa.DEFAULT_PRICE, Sofa.DEFAULT_SEAT_COUNT)),
    /** A low coffee table. */
    COFFEE_TABLE(CoffeeTable.TYPE_NAME, Category.LIVING_STUDY, CoffeeTable.DEFAULT_WIDTH, CoffeeTable.DEFAULT_HEIGHT,
            (x, y, r) -> new CoffeeTable(newId(), CoffeeTable.TYPE_NAME, x, y, CoffeeTable.DEFAULT_WIDTH,
                    CoffeeTable.DEFAULT_HEIGHT, r, CoffeeTable.DEFAULT_PRICE, false)),
    /** A media console with a TV. */
    TV_STAND(TVStand.TYPE_NAME, Category.LIVING_STUDY, TVStand.DEFAULT_WIDTH, TVStand.DEFAULT_HEIGHT,
            (x, y, r) -> new TVStand(newId(), TVStand.TYPE_NAME, x, y, TVStand.DEFAULT_WIDTH,
                    TVStand.DEFAULT_HEIGHT, r, TVStand.DEFAULT_PRICE)),
    /** A larger multi-purpose table. */
    DINING_TABLE(DiningTable.TYPE_NAME, Category.LIVING_STUDY, DiningTable.DEFAULT_WIDTH, DiningTable.DEFAULT_HEIGHT,
            (x, y, r) -> new DiningTable(newId(), DiningTable.TYPE_NAME, x, y, DiningTable.DEFAULT_WIDTH,
                    DiningTable.DEFAULT_HEIGHT, r, DiningTable.DEFAULT_PRICE, DiningTable.DEFAULT_SEAT_COUNT)),
    /** A shelving unit. */
    BOOKSHELF(Bookshelf.TYPE_NAME, Category.STORAGE_DECOR, Bookshelf.DEFAULT_WIDTH, Bookshelf.DEFAULT_HEIGHT,
            (x, y, r) -> new Bookshelf(newId(), Bookshelf.TYPE_NAME, x, y, Bookshelf.DEFAULT_WIDTH,
                    Bookshelf.DEFAULT_HEIGHT, r, Bookshelf.DEFAULT_PRICE, Bookshelf.DEFAULT_SHELF_COUNT)),
    /** A potted indoor plant. */
    PLANT(Plant.TYPE_NAME, Category.STORAGE_DECOR, Plant.DEFAULT_WIDTH, Plant.DEFAULT_HEIGHT,
            (x, y, r) -> new Plant(newId(), Plant.TYPE_NAME, x, y, Plant.DEFAULT_WIDTH, Plant.DEFAULT_HEIGHT, r,
                    Plant.DEFAULT_PRICE)),
    /** A walkable floor carpet. */
    RUG(Rug.TYPE_NAME, Category.STORAGE_DECOR, Rug.DEFAULT_WIDTH, Rug.DEFAULT_HEIGHT,
            (x, y, r) -> new Rug(newId(), Rug.TYPE_NAME, x, y, Rug.DEFAULT_WIDTH, Rug.DEFAULT_HEIGHT, r,
                    Rug.DEFAULT_PRICE)),
    /** An entryway shoe rack. */
    SHOE_RACK(ShoeRack.TYPE_NAME, Category.STORAGE_DECOR, ShoeRack.DEFAULT_WIDTH, ShoeRack.DEFAULT_HEIGHT,
            (x, y, r) -> new ShoeRack(newId(), ShoeRack.TYPE_NAME, x, y, ShoeRack.DEFAULT_WIDTH,
                    ShoeRack.DEFAULT_HEIGHT, r, ShoeRack.DEFAULT_PRICE, ShoeRack.DEFAULT_TIER_COUNT)),
    /** A standing lamp that lights a circle around it. */
    FLOOR_LAMP(FloorLamp.TYPE_NAME, Category.LIGHTING_APPLIANCES, FloorLamp.DEFAULT_WIDTH, FloorLamp.DEFAULT_HEIGHT,
            (x, y, r) -> new FloorLamp(newId(), FloorLamp.TYPE_NAME, x, y, FloorLamp.DEFAULT_WIDTH,
                    FloorLamp.DEFAULT_HEIGHT, r, FloorLamp.DEFAULT_PRICE, FloorLamp.DEFAULT_LIGHT_RADIUS)),
    /** An indoor air purifier. */
    AIR_PURIFIER(AirPurifier.TYPE_NAME, Category.LIGHTING_APPLIANCES, AirPurifier.DEFAULT_WIDTH,
            AirPurifier.DEFAULT_HEIGHT,
            (x, y, r) -> new AirPurifier(newId(), AirPurifier.TYPE_NAME, x, y, AirPurifier.DEFAULT_WIDTH,
                    AirPurifier.DEFAULT_HEIGHT, r, AirPurifier.DEFAULT_PRICE, AirPurifier.DEFAULT_COVERAGE_RADIUS)),
    /** An inward-opening door. */
    DOOR(Door.TYPE_NAME, Category.STRUCTURE, Door.DEFAULT_WIDTH, RoomStructure.DEFAULT_THICKNESS,
            (x, y, r) -> new Door(newId(), Door.TYPE_NAME, x, y, Door.DEFAULT_WIDTH,
                    RoomStructure.DEFAULT_THICKNESS, r, true)),
    /** A window. */
    WINDOW(Window.TYPE_NAME, Category.STRUCTURE, Window.DEFAULT_WIDTH, RoomStructure.DEFAULT_THICKNESS,
            (x, y, r) -> new Window(newId(), Window.TYPE_NAME, x, y, Window.DEFAULT_WIDTH,
                    RoomStructure.DEFAULT_THICKNESS, r));

    /** Palette groups. */
    public enum Category {
        /** Sleeping and dressing furniture. */
        BEDROOM("Bedroom"),
        /** Seating, tables and work furniture. */
        LIVING_STUDY("Living & Study"),
        /** Shelving and decorative items. */
        STORAGE_DECOR("Storage & Decor"),
        /** Lamps and household appliances. */
        LIGHTING_APPLIANCES("Lighting & Appliances"),
        /** Doors and windows mounted on walls. */
        STRUCTURE("Doors & Windows");

        private final String displayName;

        Category(String displayName) {
            this.displayName = displayName;
        }

        /**
         * Returns the heading shown in the palette.
         *
         * @return the display name
         */
        public String getDisplayName() {
            return displayName;
        }
    }

    /** Creates a new object of one type. */
    @FunctionalInterface
    public interface Factory {
        /**
         * Creates an object with default size and a fresh id.
         *
         * @param x        left edge of the footprint (cm)
         * @param y        top edge of the footprint (cm)
         * @param rotation clockwise rotation, a multiple of 90
         * @return the new object
         */
        RoomObject create(double x, double y, int rotation);
    }

    private final String displayName;
    private final Category category;
    private final double defaultWidth;
    private final double defaultHeight;
    private final Factory factory;

    ObjectType(String displayName, Category category, double defaultWidth, double defaultHeight, Factory factory) {
        this.displayName = displayName;
        this.category = category;
        this.defaultWidth = defaultWidth;
        this.defaultHeight = defaultHeight;
        this.factory = factory;
    }

    /**
     * Returns the label shown in the palette, equal to the model type name.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the palette group.
     *
     * @return the category
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Returns the default unrotated width.
     *
     * @return width in cm
     */
    public double getDefaultWidth() {
        return defaultWidth;
    }

    /**
     * Returns the default unrotated height (depth, or wall thickness for structures).
     *
     * @return height in cm
     */
    public double getDefaultHeight() {
        return defaultHeight;
    }

    /**
     * Tells whether this type is a wall-mounted structure.
     *
     * @return {@code true} for doors and windows
     */
    public boolean isStructure() {
        return category == Category.STRUCTURE;
    }

    /**
     * Creates a new instance with default size and a fresh id.
     *
     * @param x        left edge of the footprint (cm)
     * @param y        top edge of the footprint (cm)
     * @param rotation clockwise rotation, a multiple of 90
     * @return the new object
     */
    public RoomObject create(double x, double y, int rotation) {
        return factory.create(x, y, rotation);
    }

    /**
     * Returns every type in the given category, in declaration order.
     *
     * @param category the category
     * @return the matching types
     */
    public static List<ObjectType> inCategory(Category category) {
        return Arrays.stream(values()).filter(t -> t.category == category).toList();
    }

    /**
     * Finds a type by enum constant name, e.g. {@code "BED"} (used for drag-and-drop payloads).
     *
     * @param name the constant name
     * @return the type, or empty if unknown
     */
    public static Optional<ObjectType> fromName(String name) {
        return Arrays.stream(values()).filter(t -> t.name().equals(name)).findFirst();
    }

    private static String newId() {
        return UUID.randomUUID().toString();
    }
}
