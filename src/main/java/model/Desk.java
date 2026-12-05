package model;

/**
 * A work desk. At rotation 0 its back is to the north and the user sits on the south side
 * looking north. Desks need natural light and space for a chair in front of them.
 */
public class Desk extends Furniture {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Desk";
    /** Default width (cm). */
    public static final double DEFAULT_WIDTH = 120;
    /** Default depth (cm). */
    public static final double DEFAULT_HEIGHT = 60;
    /** Default price. */
    public static final double DEFAULT_PRICE = 3500;
    /** Ergonomic space needed behind the desk edge to pull out a chair and sit (cm). */
    public static final double SEATING_CLEARANCE = 75;

    /**
     * Creates a desk with full state.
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
    public Desk(String id, String name, double x, double y, double width, double height, int rotation, double price) {
        super(id, name, x, y, width, height, rotation, price);
    }

    /**
     * Creates a default-sized, unrotated desk at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public Desk(double x, double y) {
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
     * Tells whether this desk should be lit by a window.
     *
     * @return always {@code true} for a desk
     */
    public boolean requiresNaturalLight() {
        return true;
    }

    /**
     * Returns the direction a seated user looks in (toward the back of the desk).
     *
     * @return the opposite of the seating side
     */
    public Direction getUserViewDirection() {
        return getFacing().opposite();
    }

    /**
     * A chair may be tucked under a desk.
     *
     * @return always {@code true}
     */
    @Override
    public boolean canTuckChairUnder() {
        return true;
    }

    /**
     * Returns the seating space needed in front of the desk.
     *
     * @return {@link #SEATING_CLEARANCE}
     */
    @Override
    public double getRequiredFrontClearance() {
        return SEATING_CLEARANCE;
    }
}
