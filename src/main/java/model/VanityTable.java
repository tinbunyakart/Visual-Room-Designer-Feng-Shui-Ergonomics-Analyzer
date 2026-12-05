package model;

/**
 * A dressing table with a built-in mirror along its back edge. At rotation 0 the mirror is at
 * the north edge and its glass faces south, toward the person sitting on the south side; that
 * front side needs {@link #SEATING_CLEARANCE} for a stool. Because it carries a mirror, it is
 * {@link Reflective} and is checked by the same Feng Shui mirror rule as a standing {@link Mirror}.
 * A chair or stool may be tucked under it.
 */
public class VanityTable extends Furniture implements Reflective {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Vanity Table";
    /** Default width (cm). */
    public static final double DEFAULT_WIDTH = 100;
    /** Default depth (cm). */
    public static final double DEFAULT_HEIGHT = 45;
    /** Default price. */
    public static final double DEFAULT_PRICE = 5500;
    /** Space needed in front for a stool and the seated user (cm). */
    public static final double SEATING_CLEARANCE = 60;

    /**
     * Creates a vanity table with full state.
     *
     * @param id       unique identifier
     * @param name     display name
     * @param x        left edge (cm)
     * @param y        top edge (cm)
     * @param width    width (cm)
     * @param height   depth (cm)
     * @param rotation clockwise rotation, a multiple of 90
     * @param price    purchase price
     */
    public VanityTable(String id, String name, double x, double y, double width, double height, int rotation,
                       double price) {
        super(id, name, x, y, width, height, rotation, price);
    }

    /**
     * Creates a default-sized, unrotated vanity table at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public VanityTable(double x, double y) {
        super(TYPE_NAME, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_PRICE);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    /**
     * Returns the direction the built-in mirror faces: toward the seated user at the front.
     *
     * @return the facing direction
     */
    @Override
    public Direction getReflectionDirection() {
        return getFacing();
    }

    /**
     * Returns the side the user sits on.
     *
     * @return the facing direction
     */
    public Direction getSeatingDirection() {
        return getFacing();
    }

    /**
     * A stool or chair may be tucked under the table.
     *
     * @return always {@code true}
     */
    @Override
    public boolean canTuckChairUnder() {
        return true;
    }

    /**
     * Returns the seating space needed in front of the table.
     *
     * @return {@link #SEATING_CLEARANCE}
     */
    @Override
    public double getRequiredFrontClearance() {
        return SEATING_CLEARANCE;
    }
}
