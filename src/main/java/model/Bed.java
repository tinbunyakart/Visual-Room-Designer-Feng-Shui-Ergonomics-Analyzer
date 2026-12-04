package model;

/**
 * A bed. At rotation 0 the headboard is on the north (top) side and the foot points south.
 * The Feng Shui rule uses {@link #getHeadboardDirection()} and {@link #getFootDirection()}.
 */
public class Bed extends Furniture {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Bed";
    /** Default width across the mattress for a queen bed (cm). */
    public static final double DEFAULT_WIDTH = 160;
    /** Default length from headboard to foot (cm). */
    public static final double DEFAULT_HEIGHT = 200;
    /** Default price. */
    public static final double DEFAULT_PRICE = 8000;

    /**
     * Creates a bed with full state.
     *
     * @param id       unique identifier
     * @param name     display name
     * @param x        left edge (cm)
     * @param y        top edge (cm)
     * @param width    width across the mattress (cm)
     * @param height   length from headboard to foot (cm)
     * @param rotation clockwise rotation, a multiple of 90
     * @param price    purchase price
     */
    public Bed(String id, String name, double x, double y, double width, double height, int rotation, double price) {
        super(id, name, x, y, width, height, rotation, price);
    }

    /**
     * Creates a default-sized, unrotated bed at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public Bed(double x, double y) {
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
     * Returns the direction the foot of the bed points to.
     *
     * @return the foot direction (equal to the facing direction)
     */
    public Direction getFootDirection() {
        return getFacing();
    }

    /**
     * Returns the side the headboard is on; this side should rest against a wall.
     *
     * @return the headboard direction (opposite of the foot)
     */
    public Direction getHeadboardDirection() {
        return getFacing().opposite();
    }
}
