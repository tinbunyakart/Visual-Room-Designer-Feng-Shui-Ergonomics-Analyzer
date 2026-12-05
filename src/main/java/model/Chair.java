package model;

/**
 * A light chair. It may be tucked under a desk or dining table (its footprint may overlap them)
 * and it is easily moved, so walkway checks do not treat it as a fixed obstacle.
 */
public class Chair extends Furniture {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Chair";
    /** Default width (cm). */
    public static final double DEFAULT_WIDTH = 50;
    /** Default depth (cm). */
    public static final double DEFAULT_HEIGHT = 50;
    /** Default price. */
    public static final double DEFAULT_PRICE = 1500;

    /**
     * Creates a chair with full state.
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
    public Chair(String id, String name, double x, double y, double width, double height, int rotation, double price) {
        super(id, name, x, y, width, height, rotation, price);
    }

    /**
     * Creates a default-sized, unrotated chair at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public Chair(double x, double y) {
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
     * A chair may be tucked under furniture that allows it, such as a {@link Desk} or a
     * {@link DiningTable} (decided polymorphically by {@link Furniture#canTuckChairUnder()}).
     *
     * @param other the other object
     * @return {@code true} if {@code other} is furniture that accepts tucked chairs
     */
    @Override
    public boolean canOverlap(RoomObject other) {
        return other instanceof Furniture furniture && furniture.canTuckChairUnder();
    }

    /**
     * Chairs are light and easily pushed aside.
     *
     * @return always {@code true}
     */
    @Override
    public boolean isEasilyMovable() {
        return true;
    }
}
