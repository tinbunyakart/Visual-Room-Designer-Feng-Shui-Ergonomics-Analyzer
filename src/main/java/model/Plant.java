package model;

/**
 * A potted indoor plant used as room decor. Its pot is round, so its diameter is the smaller
 * side of its footprint.
 */
public class Plant extends Furniture {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Plant";
    /** Default width (cm). */
    public static final double DEFAULT_WIDTH = 45;
    /** Default depth (cm). */
    public static final double DEFAULT_HEIGHT = 45;
    /** Default price. */
    public static final double DEFAULT_PRICE = 600;

    /**
     * Creates a plant with full state.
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
    public Plant(String id, String name, double x, double y, double width, double height, int rotation,
                 double price) {
        super(id, name, x, y, width, height, rotation, price);
    }

    /**
     * Creates a default-sized potted plant at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public Plant(double x, double y) {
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
     * Returns the diameter of the round pot.
     *
     * @return the smaller of width and height (cm)
     */
    public double getPotDiameter() {
        return Math.min(getWidth(), getHeight());
    }
}
