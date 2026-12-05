package model;

/**
 * A low media console carrying a TV. At rotation 0 the screen faces south, toward the viewers.
 */
public class TVStand extends Furniture {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "TV Stand";
    /** Default width (cm). */
    public static final double DEFAULT_WIDTH = 160;
    /** Default depth (cm). */
    public static final double DEFAULT_HEIGHT = 45;
    /** Default price. */
    public static final double DEFAULT_PRICE = 4500;

    /**
     * Creates a TV stand with full state.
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
    public TVStand(String id, String name, double x, double y, double width, double height, int rotation,
                   double price) {
        super(id, name, x, y, width, height, rotation, price);
    }

    /**
     * Creates a default-sized, unrotated TV stand at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public TVStand(double x, double y) {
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
     * Returns the direction the TV screen faces.
     *
     * @return the facing direction
     */
    public Direction getScreenDirection() {
        return getFacing();
    }
}
